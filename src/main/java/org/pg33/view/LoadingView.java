package org.pg33.view;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class LoadingView implements Initializable {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(LoadingView.class);
    
    @FXML private ProgressBar loadingProgressBar;
    public Scene sceneLoading;
    private StageController stageController;

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Loading Screen started");
        
        if (loadingProgressBar != null) {
            // Splash screen - animate progress bar for 3 seconds
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(loadingProgressBar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(3), new KeyValue(loadingProgressBar.progressProperty(), 1))
            );
            timeline.setOnFinished(e -> stageController.changeSceneTo("MainMenu"));
            timeline.play();
        } else {
            // Regular loading screen - wait 2 seconds
            Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2), 
                e -> stageController.changeSceneTo("MainMenu")));
            timeline.play();
        }
    }
}