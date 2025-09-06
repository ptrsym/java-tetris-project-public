package org.pg33.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.view.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StageController {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(StageController.class);
    private final Map<String, Parent> screens = new HashMap<>();  // Store loaded screens
    // List of names for screen FXML files to load
    private final String[] screenList = {"Loading", "MainMenu", "Settings", "Game", "HighScores"};
    public MainMenuView mainMenuView;
    public LoadingView loadingView;
    public SettingsView settingsView;
    public GameView gameView;
    public HighScoresView highScoresView;
    public GameController gameController;
    public Alert exitConfirmation;
    public Alert quitConfirmation;
    public Alert saveSettingsConfirmation;
    public Alert saveHighScoresConfirmation;
    private Stage stage;
    private StackPane root;  // Main container for all screens

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void initializeRoot() {
        this.root = new StackPane();  // Create the main container
        // creates confirmation alert windows for quiting or exiting game
        this.exitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit the game?", ButtonType.YES, ButtonType.NO);
        this.quitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to quit your current game?", ButtonType.YES, ButtonType.NO);
        this.saveSettingsConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to save the settings?", ButtonType.YES, ButtonType.NO);
        this.saveHighScoresConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to save the your High Score?", ButtonType.YES, ButtonType.NO);
        this.loadScreens();
        this.gameController = new GameController();
        this.gameController.injectStageController(this);
    }

    public void loadScreens() {
        // Load all FXML screens into memory from screenList names
        for (String screen : screenList) {
            try {
                screens.put(screen, loadScreen(screen));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        logger.info("All screens loaded: {}", screens.keySet());
    }

    /**
     * This Method loads screen from the FXML file for the given string.
     * <br><br>
     * After Loading the FXML File and
     *
     * @param screenName The String of the FXML file to load (without the .fxml extension)
     * @return The JavaFX Parent element from the FXML file
     * @throws IOException If an issue with file occurs
     */
    private Parent loadScreen(String screenName) throws IOException {
        logger.info("Loading Screen fxml: {}", screenName);
        String fxmlPath = "/fxml/" + screenName + ".fxml";
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent screen = loader.load();

        // Inject this StageController into the screen's viewController
        Object viewController = loader.getController();
        if (viewController instanceof LoadingView) {
            ((LoadingView) viewController).injectStageController(this);
            this.loadingView = (LoadingView) viewController;
        }
        if (viewController instanceof MainMenuView) {
            ((MainMenuView) viewController).injectStageController(this);
            this.mainMenuView = (MainMenuView) viewController;
        }
        if (viewController instanceof SettingsView) {
            ((SettingsView) viewController).injectStageController(this);
            this.settingsView = (SettingsView) viewController;
        }
        if (viewController instanceof GameView) {
            ((GameView) viewController).injectStageController(this);
            this.gameView = (GameView) viewController;
        }
        if (viewController instanceof HighScoresView) {
            ((HighScoresView) viewController).injectStageController(this);
            this.highScoresView = (HighScoresView) viewController;
            this.highScoresView.updateHighScores(HighScoresModel.getInstance().getHighScores());
        }
        // Add other viewController types as needed here and in the screensList.

        return screen;
    }

    public void changeSceneTo(String screenName) {
        Parent screen = screens.get(screenName);
        if (screen != null) {
            // Replace all children with new screen
            root.getChildren().setAll(screen);
            logger.debug("Changed to screen: {}", screenName);
        } else {
            logger.error(" Screen not found: {}", screenName);
        }
    }

    public StackPane getRoot() {
        return root;
    }

    public Scene getScene() {
        return this.stage.getScene();
    }

    public void showStage() {
        this.stage.show();
    }
}