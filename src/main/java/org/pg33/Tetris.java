package org.pg33;

import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.commons.io.IOUtils;
import org.pg33.audio.Music;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.pg33.controller.SoundController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class Tetris extends Application {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(Tetris.class);

//    private static final double ASPECT_RATIO = 743.0 / 881.0; // closest aspect ratio to game screen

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

        // Create scene with StackPane root
//        Scene scene = new Scene(stageController.getRoot(), 743, 881);
//        Scene scene = new Scene(stageController.getRoot());
//        primaryStage.setScene(scene);
//        primaryStage.setMinWidth(900);
//        primaryStage.setMinHeight(1000);



        // Setup resize listener
//        primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> stageController.layout());
//        primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> stageController.layout());

        // Maintain aspect Ratio
        // Listener to adjust height from width changes
//        primaryStage.widthProperty().addListener((observable, oldWidth, newWidth) -> {
//            double newHeight = newWidth.doubleValue() / ASPECT_RATIO;
//            primaryStage.setHeight(newHeight);
//        });
        // Listener to adjust width from height changes
//        primaryStage.heightProperty().addListener((observable, oldHeight, newHeight) -> {
//            double newWidth = newHeight.doubleValue() * ASPECT_RATIO;
//            primaryStage.setWidth(newWidth);
//        });

        // Start with loading screen
        stageController.changeSceneTo("Loading");
        stageController.showStage();
        SoundController soundController = new SoundController();
        soundController.playMusic(Music.THEME);

        logger.info("Started Tetris with StackPane navigation.");
    }

    public List<String> getSceneList() {
        return IOUtils.readLines(Objects.requireNonNull(Tetris.class.getClassLoader().getResourceAsStream("JavaFX/scenes/")), StandardCharsets.UTF_8);
    }
}