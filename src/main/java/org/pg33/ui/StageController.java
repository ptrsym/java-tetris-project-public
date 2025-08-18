package org.pg33.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StageController {
    static final Logger logger = LoggerFactory.getLogger(StageController.class);

    private Stage stage;
    private StackPane root;  // Main container for all screens
    private final Map<String, Parent> screens = new HashMap<>();  // Store loaded screens
    public MainMenuController mainMenuController;
    public LoadingController loadingController;
    public SettingsController settingsController;
    public GameController gameController;
    public HighScoresController highScoresController;
    public Alert exitConfirmation;
    public Alert quitConfirmation;

    // List of names for screen FXML files to load
    private final String[] screenList = {"Loading", "MainMenu", "Settings", "Game", "HighScores"};

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void initializeRoot() {
        this.root = new StackPane();  // Create the main container
        // creates confirmation alert windows for quiting or exiting game
        this.exitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit the game?", ButtonType.YES, ButtonType.NO);
        this.quitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to quit your current game?", ButtonType.YES, ButtonType.NO);
    }

    public void loadScreens() throws IOException {
        // Load all FXML screens into memory from screenList names
        for (String screen : screenList) {
            screens.put(screen, loadScreen(screen));
        }

        logger.info("All screens loaded: {}", screens.keySet());
    }

    private Parent loadScreen(String screenName) throws IOException {
        logger.info("Loading Screen fxml: {}", screenName);
        String fxmlPath = "/JavaFX/scenes/" + screenName + ".fxml";
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent screen = loader.load();

        // Inject this StageController into the screen's controller
        Object controller = loader.getController();
        if (controller instanceof LoadingController) {
            ((LoadingController) controller).injectStageController(this);
            this.loadingController = (LoadingController) controller;
        }
        if (controller instanceof MainMenuController) {
            ((MainMenuController) controller).injectStageController(this);
            this.mainMenuController = (MainMenuController) controller;
        }
        if (controller instanceof SettingsController) {
            ((SettingsController) controller).injectStageController(this);
            this.settingsController = (SettingsController) controller;
        }
        if (controller instanceof GameController) {
            ((GameController) controller).injectStageController(this);
            this.gameController = (GameController) controller;
        }
        if (controller instanceof HighScoresController) {
            ((HighScoresController) controller).injectStageController(this);
            this.highScoresController = (HighScoresController) controller;
        }
        // Add other controller types as needed here and in the screensList.

        return screen;
    }

    public void changeSceneTo(String screenName) {
        Parent screen = screens.get(screenName);
        if (screen != null) {
            // Replace all children with new screen
            root.getChildren().setAll(screen);
            logger.debug("Root - Current StyleSheets: {}", root.getStylesheets());
            logger.debug("screen - Current StyleSheets: {}", screen.getStylesheets());
            logger.info("Changed to screen: {}", screenName);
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