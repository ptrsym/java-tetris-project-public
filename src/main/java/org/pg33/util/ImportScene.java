package org.pg33.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import org.pg33.Tetris;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

/**
 * This class imports JavaFX Scene from .fxml files stored in resources/JavaFX/scenes/ directory
 */
public class ImportScene {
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
