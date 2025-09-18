package org.pg33.controller;

import javafx.beans.property.DoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.pg33.Tetris;
import org.pg33.model.SettingsModel;
import org.pg33.model.pane.ScreenPane;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.view.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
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

    private final Map<String, ScreenPane> screens = new HashMap<>();  // Store loaded screens
    // List of names for screen FXML files to load
    private final String[] standardScreenList = {"Loading", "MainMenu", "Settings", "HighScores"};

    public MainMenuView mainMenuView;
    public LoadingView loadingView;
    public SettingsView settingsView;
    public GameView gameView;
    public PlayerView player1View;
    public PlayerView player2View;
    public HighScoresView highScoresView;
    public GameController gameController;
    public Alert exitConfirmation;
    public Alert quitConfirmation;
    public Alert saveSettingsConfirmation;
    public Alert saveHighScoresConfirmation;
    private Stage stage;
    private StackPane root;  // Main container for all screens
    private String currentScreen;
    private SettingsModel settingsModel;
    private double currentAspectRatio;

    private double prefHeight;
    private double prefWidth;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void initializeRoot() {
        this.root = new StackPane();  // Create the main container

        Scene scene = new Scene(root);
        this.stage.setScene(scene);
        // creates confirmation alert windows for quiting or exiting game
        this.exitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit the game?", ButtonType.YES, ButtonType.NO);
        this.quitConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to quit your current game?", ButtonType.YES, ButtonType.NO);
        this.saveSettingsConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to save the settings?", ButtonType.YES, ButtonType.NO);
        this.saveHighScoresConfirmation = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to save the your High Score?", ButtonType.YES, ButtonType.NO);
        this.loadStandardScreens();
        this.gameController = new GameController();
        this.gameController.injectStageController(this);
        this.settingsModel = SettingsModel.getInstance();
    }

    public void loadStandardScreens() {
        // Load all FXML screens into memory from standardScreenList names
        for (String screen : standardScreenList) {
            try {
                screens.put(screen, loadStandardScreen(screen));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        logger.info("Screens loaded: {}", screens.keySet());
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
    private ScreenPane loadStandardScreen(String screenName) throws IOException {
        logger.info("Loading Screen fxml: {}", screenName);
        ArrayList<Object> loaded = loadFXML(screenName);
        StackPane stackPane = (StackPane) loaded.getFirst();
        Object viewController = loaded.get(1);

        // Inject this StageController into the screen's viewController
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
        if (viewController instanceof HighScoresView) {
            ((HighScoresView) viewController).injectStageController(this);
            this.highScoresView = (HighScoresView) viewController;
            this.highScoresView.updateHighScores(HighScoresModel.getInstance().getHighScores());
        }
        // Add other viewController types as needed here and in the screensList.

        return new ScreenPane(stackPane);
    }

    private ArrayList<Object> loadFXML(String name) {
        logger.info("Loading fxml: {}", name);
        ArrayList<Object> list = new ArrayList<>();
        String fxmlPath = "/fxml/" + name + ".fxml";
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        try {
            list.add(loader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        list.add(loader.getController());
        logger.debug("Loaded {}; {}; {}", name, list.getFirst(), list.get(1));

        return list;
    }


    /**
     * This Method loads screen from the FXML file for the given string.
     * <br><br>
     * After Loading the FXML File and
     */
    public void loadGameView() {
        logger.info("Loading Screen Game");
        int cols = settingsModel.getFieldWidth();
        int rows = settingsModel.getFieldHeight();
        ArrayList<Object> gameLoaded = loadFXML("Game");
        StackPane gameStackPane = (StackPane) gameLoaded.getFirst();
        GameView gameView = (GameView) gameLoaded.get(1);
        gameView.injectStageController(this);
        this.gameView = gameView;
        HBox gameHBox = (HBox) gameStackPane.getChildren().getFirst();

        ArrayList<Object> player1Loaded = loadFXML("Player1");
        StackPane player1StackPane = (StackPane) player1Loaded.getFirst();
        this.player1View = (PlayerView) player1Loaded.get(1);
        player1View.injectStageController(this);
        this.player1View.reconfigureGameGrid(cols, rows);
        player1StackPane.setId("screenGamePlayer1");

        gameHBox.getChildren().add(player1StackPane);

        logger.debug("Player1 GameScreen: {}", player1StackPane);
        logger.debug("Player1 PlayerView: {}", player1View);
        logger.debug("Player1 loaded list: {}", player1Loaded);

        if (settingsModel.getExtendedPlayEnabled()) {
            logger.debug("Extended Mode Enabled: 2 Player Mode");
            ArrayList<Object> player2Loaded = loadFXML("Player2");
            StackPane player2StackPane = (StackPane) player2Loaded.getFirst();
            this.player2View = (PlayerView) player2Loaded.get(1);
            player2View.injectStageController(this);

            this.player2View.reconfigureGameGrid(cols, rows);
            player2StackPane.setId("screenGamePlayer2");
            gameHBox.getChildren().add(player2StackPane);
            gameHBox.setPadding(new Insets(10,10,10,10));

            player1View.getPlayerStartButton().setText("Ready!");
            player2View.getPlayerStartButton().setText("Ready!");

            logger.debug("Player2 GameScreen: {}", player2StackPane);
            logger.debug("Player2 PlayerView: {}", player2View);
            logger.debug("Player2 loaded list: {}", player2Loaded);
        }

        ScreenPane screen = new ScreenPane(gameStackPane);

        logger.debug("Game Screen StackPane Width: {}; Height: {}", gameStackPane.getMinWidth(), gameStackPane.getMinHeight());
        screens.put("Game", screen);
    }

    public void changeScreenTo(String screenName) {

        if (this.currentScreen != null) {
            logger.debug("Change Scene To: {}; From: {}", screenName, this.currentScreen);
            ScreenPane currentScreen = screens.get(this.currentScreen);

            currentScreen.scaleXProperty().unbind();
            currentScreen.scaleYProperty().unbind();
        } else {
            logger.debug("Change Scene To: {}; From: Current Scene is null.", screenName);
        }

        ScreenPane screen = screens.get(screenName);

        this.currentScreen = screenName;

        screen.updateSize();

        double width = screen.getPrefWidthValue();
        double height = screen.getMinHeightValue();

        this.stage.setWidth(width);
        this.stage.setHeight(height);

        updateAspectRatio(width, height);

        root.getChildren().setAll(screen);
        root.layout();

        screen.scaleXProperty().bind(root.getScene().widthProperty().divide(width));
        screen.scaleYProperty().bind(root.getScene().heightProperty().divide(height));
    }

    public void restartGame() {
        int cols = settingsModel.getFieldWidth();
        int rows = settingsModel.getFieldHeight();
        this.player1View.reconfigureGameGrid(cols, rows);
        if (settingsModel.getExtendedPlayEnabled()) {
            this.player2View.reconfigureGameGrid(cols, rows);
        }

    }

//    public Object getFxmlElementByName(String name) {
//        String lookupName = "#" + name;
//        return this.getScene().lookup(lookupName);
//    }

    public void updateAspectRatio(double width, double height) {
        currentAspectRatio = width / height;
    }

//    public StackPane lookupScreen(String screenName) {
//        String lookupName = "#" + screenName;
//        return (StackPane) this.getScene().lookup(lookupName);
//    }

    public StackPane getRoot() {
        return root;
    }

    public Scene getScene() {
        return this.stage.getScene();
    }

    public void showStage() {
        this.stage.show();
    }

//    public double getPrefHeight() {
//        return prefHeight;
//    }
//
//    public void setPrefHeight(double prefHeight) {
//        this.prefHeight = prefHeight;
//    }
//
//    public double getPrefWidth() {
//        return prefWidth;
//    }
//
//    public void setPrefWidth(double prefWidth) {
//        this.prefWidth = prefWidth;
//    }

    public StageController getStageController() {
        return this;
    }

    public boolean isCurrentScreen(String currentScreen) {
        return this.currentScreen.equals(currentScreen);
    }
}