package org.pg33.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import org.pg33.util.HighScores;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StageController {
    static final Logger logger = LoggerFactory.getLogger(StageController.class);

    private Stage stage;
    private StackPane root;  // Main container for all screens
    private Map<String, Parent> screens = new HashMap<>();  // Store loaded screens

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void initializeRoot() {
        this.root = new StackPane();  // Create the main container
    }

    public void loadScreens() throws IOException {
        // Load all FXML screens into memory
        screens.put("Loading", loadScreen("/JavaFX/scenes/Loading.fxml"));  
        screens.put("MainMenu", loadScreen("/JavaFX/scenes/MainMenu.fxml"));
        screens.put("Game", loadScreen("/JavaFX/scenes/Game.fxml"));
        screens.put("Settings", loadScreen("/JavaFX/scenes/Settings.fxml"));
        screens.put("HighScores", loadScreen("/JavaFX/scenes/HighScores.fxml"));
        //TODO: Add configuration screen

        logger.info("All screens loaded: {}", screens.keySet());
    }

    private Parent loadScreen(String fxmlPath) throws IOException {
        logger.info("Loading Screen fxml: {}", fxmlPath);
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent screen = loader.load();
        // Inject this StageController into the screen's controller
        Object controller = loader.getController();
        if (controller instanceof LoadingController) {
            ((LoadingController) controller).injectStageController(this);
        }
        if (controller instanceof MainMenuController) {
            ((MainMenuController) controller).injectStageController(this);
        }
        if (controller instanceof SettingsController) {
            ((SettingsController) controller).injectStageController(this);
        }
        if (controller instanceof GameController) {
            ((GameController) controller).injectStageController(this);
        }
        if (controller instanceof HighScoresController) {
            ((HighScoresController) controller).injectStageController(this);
        }
        // Add other controller types as needed.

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