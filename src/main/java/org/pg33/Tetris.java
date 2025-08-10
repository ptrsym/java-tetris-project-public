package org.pg33;

import javafx.application.Application;
import javafx.beans.binding.DoubleBinding;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.commons.io.IOUtils;
import org.pg33.ui.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class Tetris extends Application {
    static final Logger logger = LoggerFactory.getLogger(Tetris.class);

    private static final double ASPECT_RATIO = 743.0 / 881.0; // closest aspect ratio to game screen

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        super.init();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        logger.info("Starting Tetris.");
        primaryStage.setTitle("Tetris");

        // Create StackPane-based navigation
        StageController stageController = new StageController();
        stageController.setStage(primaryStage);
        stageController.initializeRoot();  // Create StackPane
        stageController.loadScreens();     // Load all screens

        // Create scene with StackPane root
        Scene scene = new Scene(stageController.getRoot(), 743, 881);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(743);
        primaryStage.setMinHeight(881);

        // Maintain aspect Ratio
        // Listener to adjust height from width changes
        primaryStage.widthProperty().addListener((observable, oldWidth, newWidth) -> {
            double newHeight = newWidth.doubleValue() / ASPECT_RATIO;
            primaryStage.setHeight(newHeight);
        });
        // Listener to adjust width from height changes
        primaryStage.heightProperty().addListener((observable, oldHeight, newHeight) -> {
            double newWidth = newHeight.doubleValue() * ASPECT_RATIO;
            primaryStage.setWidth(newWidth);
        });

        // Start with loading screen
        stageController.changeSceneTo("Loading");
        stageController.showStage();

        logger.info("Started Tetris with StackPane navigation.");
    }

    public List<String> getSceneList() {
        return IOUtils.readLines(Objects.requireNonNull(Tetris.class.getClassLoader()
                .getResourceAsStream("JavaFX/scenes/")), StandardCharsets.UTF_8);
    }
}