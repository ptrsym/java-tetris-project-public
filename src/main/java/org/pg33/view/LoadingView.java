package org.pg33.view;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Class to control the layout/view of the Loading Screen
 */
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
    @FXML
    private StackPane loadingScreen;
    /**
     * FXML ProgressBar element for the Loading Screen.
     */
    @FXML
    private ProgressBar loadingProgressBar;
    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;

    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * <br>
     *
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    /**
     * This Method Initialises this view and show the animated progress bar.
     *
     * @param location  The location used to resolve relative paths for the root object, or
     *                  {@code null} if the location is not known.
     * @param resources The resources used to localize the root object, or {@code null} if
     *                  the root object was not localized.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Loading Screen started");

        if (loadingProgressBar != null) {
            // Splash screen - animate progress bar for 3 seconds
            Timeline timeline = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(loadingProgressBar.progressProperty(), 0)), new KeyFrame(Duration.seconds(0.1), new KeyValue(loadingProgressBar.progressProperty(), 1)));
            timeline.setOnFinished(e -> stageController.changeSceneTo("MainMenu"));
            timeline.play();
        } else {
            // Regular loading screen - wait 2 seconds
            Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> stageController.changeSceneTo("MainMenu")));
            timeline.play();
        }
    }
}