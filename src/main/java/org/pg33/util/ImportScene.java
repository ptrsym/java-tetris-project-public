package org.pg33.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import org.pg33.Tetris;
import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

/**
 * This class imports JavaFX Scene from .fxml files stored in resources/JavaFX/scenes/ directory
 */
public class ImportScene {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(ImportScene.class);

    public static Scene getScene(String sceneName) throws IOException {
        logger.info("Loading Scene from resource file: {}", sceneName);
        String sceneDirectory = "JavaFX/scenes/";
        String sceneFilePath = sceneDirectory + sceneName + ".fxml";

        URL urlScene = Tetris.class.getClassLoader().getResource(sceneFilePath);

        assert urlScene != null;
        Scene scene = FXMLLoader.load(urlScene);

        return FXMLLoader.load(urlScene);
    }
}
