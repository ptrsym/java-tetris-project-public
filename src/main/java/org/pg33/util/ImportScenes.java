package org.pg33.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import org.apache.commons.io.IOUtils;
import org.pg33.Tetris;
import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * This class imports JavaFX Scenes for .fxml files stored in resources/JavaFX/scenes/ directory
 * Scenes can then be changed as required using stage.setScene(scene)
 */
public class ImportScenes {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(ImportScenes.class);

    public static Map<String, Scene> getScenes() throws IOException {
        // Get a list of all {scene}.fxml files to import for the resources/JavaFX/scenes directory.
        logger.info("Loading Scenes from resource .fxml files.");
        String sceneDirectory = "JavaFX/scenes/";
        List<String> sceneFileList = IOUtils.readLines(Objects.requireNonNull(Tetris.class.getClassLoader()
                .getResourceAsStream(sceneDirectory)), StandardCharsets.UTF_8);
        Map<String, Scene> scenes = new HashMap<>();

        logger.debug("List of Scene .fxml files found: {}", sceneFileList);
        // Load each scene into key pair map using the file name for the scene name.
        for (String sceneFile : sceneFileList) {
            logger.debug("Loading Scene File: {}", sceneFile);
            String scenePath= sceneDirectory + sceneFile;
            URL urlScene = Tetris.class.getClassLoader().getResource(scenePath);
            // Used to mark \\. as not redundant in regex expression.
            //noinspection RegExpRedundantEscape
            String sceneName = sceneFile.split("\\.(?=[^\\.]+$)")[0];

            assert urlScene != null;
            Scene scene = FXMLLoader.load(urlScene);

            scenes.put(sceneName, scene);
            logger.debug("Scene File Loaded: {}", sceneFile);
        }
        logger.info("Scenes Loaded: {}", scenes.keySet());

        return scenes;
    }
}
