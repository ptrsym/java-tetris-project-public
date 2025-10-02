package org.pg33;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.pg33.controller.SoundController;
import org.pg33.controller.StageController;
import org.pg33.external.ServerMonitor;
import org.pg33.model.Sound.SoundEffect;
import org.pg33.model.tetromino.TetrominoTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * The Main Tetris Application Class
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

    private Stage primaryStage;
    /**
     * The Main entry point for the Tetris application to run as using JavaFX.
     * @param args Any arguments passed into the application
     */
    public static void main(String[] args) {
        launch(args);
    }

//    public ArrayList<Thread> getSoundThread() {
//        return threads;
//    }

//    public static void addThread(Thread thread) {
//        threads.add(thread);
//    }

    private static ArrayList<Thread> threads = new ArrayList<>();
    private static ServerMonitor serverMonitorThread;

    public static void addThread(ServerMonitor thread) {
        serverMonitorThread = thread;
    }

    /**
     * The main entry point for all JavaFX applications. The start method is called after the init method has returned,
     * and after the system is ready for the application to begin running.
     * @param primaryStage the primary stage for this application, onto which
     * the application scene can be set.
     * Applications may create other stages, if needed, but they will not be
     * primary stages.
     * @throws IOException The Exception thrown
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        this.primaryStage = primaryStage;
        logger.info("Starting Betris.");
        this.primaryStage.setTitle("Betris");
        this.primaryStage.getIcons().add(getAppIcon());

        primaryStage.setOnCloseRequest(event -> {
            // Stop all threads
            for (Thread t : threads) {
                t.interrupt(); // Graceful shutdown
            }
            // Optional: wait for threads to finish
            for (Thread t : threads) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    // Handle interruption
                }
            }
            Platform.exit(); // Close JavaFX application
            System.exit(0);  // Ensure JVM exits
        });

        // Create StackPane-based navigation
        StageController stageController = new StageController();
        stageController.setStage(this.primaryStage);
        stageController.initializeRoot();  // Create StackPane

        // Start with loading screen
        stageController.changeScreenTo("Loading");
        stageController.showStage();
        SoundController.getInstance().playMusic(SoundController.Music.THEME);
        logger.info("Started Tetris with StackPane navigation.");
        logger.debug("TetrominoType Image Values: {}", (Object) TetrominoTypes.TetrominoImage.values());
        logger.debug("Sound EffectType Values: {}", (Object) SoundEffect.EffectType.values());
        logger.debug("Sound EffectSound Values: {}", (Object) SoundEffect.EffectSound.values());

    }

    private Image getAppIcon() {
        ArrayList<String> icons = new ArrayList<>(Arrays.asList("I-block.png", "J-block.png", "L-block.png", "O-block.png", "S-block.png", "T-block.png", "Z-block.png"));
        String appIcon = icons.get((int) (Math.random() * icons.size()));
        return new Image(Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream("images/" + appIcon)));
    }

    public void setAspectRatio(double aspectRatio) {
        // Maintain aspect Ratio
        primaryStage.widthProperty();
        // Listener to adjust height from width changes
        primaryStage.widthProperty().addListener((observable, oldWidth, newWidth) -> {
            double newHeight = newWidth.doubleValue() / aspectRatio;
            primaryStage.setHeight(newHeight);
        });
        // Listener to adjust width from height changes
        primaryStage.heightProperty().addListener((observable, oldHeight, newHeight) -> {
            double newWidth = newHeight.doubleValue() * aspectRatio;
            primaryStage.setWidth(newWidth);
        });
    }
}