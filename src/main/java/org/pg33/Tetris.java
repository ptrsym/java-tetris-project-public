package org.pg33;

import javafx.application.Application;
import javafx.stage.Stage;
import org.pg33.controller.SoundController;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * The Main Application Class
 */
public class Tetris extends Application {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(Tetris.class);

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        super.init();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        logger.info("Starting Betris.");
        primaryStage.setTitle("Betris");

        // Create StackPane-based navigation
        StageController stageController = new StageController();
        stageController.setStage(primaryStage);
        stageController.initializeRoot();  // Create StackPane

        // Start with loading screen
        stageController.changeScreenTo("Loading");
        stageController.showStage();

//        SoundController.getInstance().playMusic(SoundController.Music.THEME);
        logger.info("Started Tetris with StackPane navigation.");
    }
}