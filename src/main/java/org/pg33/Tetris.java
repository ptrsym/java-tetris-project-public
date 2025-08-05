package org.pg33;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.commons.io.IOUtils;
import org.pg33.ui.MainMenuController;
import org.pg33.ui.StageController;
import org.pg33.util.HighScores;
import org.pg33.util.ImportScenes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Tetris extends Application {
//    private Stage primaryStage;
    static final Logger logger = LoggerFactory.getLogger(Tetris.class);
//    protected Map<String, Scene> scenes;
    protected HighScores highScores;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        super.init();

//        this.scenes = ImportScenes.getScenes();
        this.highScores = new HighScores();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        logger.info("Starting Tetris.");
        primaryStage.setTitle("Tetris");

//        URL urlPrimaryStage = Tetris.class.getClassLoader().getResource("JavaFX/primaryStage.fxml");
//        logger.debug("Test: {}", urlPrimaryStage);
//        FXMLLoader fxmlLoader = new FXMLLoader(urlPrimaryStage);
//        logger.debug("Test: {}", fxmlLoader);
//        Stage stage = fxmlLoader.load();
        StageController stageController = new StageController();
        FXMLLoader fxmlLoader= new FXMLLoader();
        fxmlLoader.setController(stageController);
        stageController.setStage(primaryStage);
        stageController.loadScenes();
        stageController.changeSceneTo("Loading");
        stageController.showStage();


        // Uncomment 2 lines to test adding a new highscore:
//        HighScore newHighScore = new HighScore("Test", 987654321);
//        this.highScores.add(newHighScore);
        logger.info("Started Tetris.");
    }

    public List<String> getSceneList() {
        return IOUtils.readLines(Objects.requireNonNull(Tetris.class.getClassLoader()
                .getResourceAsStream("JavaFX/scenes/")), StandardCharsets.UTF_8);
    }
}