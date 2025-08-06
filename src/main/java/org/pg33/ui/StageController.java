package org.pg33.ui;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.pg33.util.ImportScenes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class StageController {
    static final Logger logger = LoggerFactory.getLogger(StageController.class);

    @FXML private MainMenuController mainMenuController;
    @FXML private LoadingController loadingController;
    @FXML private ConfigurationController configController;
    @FXML private GameController gameController;

    private Stage stage;
    private Map<String, Scene> scenes;

    @FXML private void initialize() {
        logger.debug("Initialising StageController.");
        mainMenuController.injectStageController(this);
        logger.debug("Injected Stage Controller into MainMenuController.");
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Scene getSceneByName(String name) {
        return this.scenes.get(name);
    }

    public void loadScenes() throws IOException {
        this.scenes = ImportScenes.getScenes();
    }

    public void changeSceneTo(String name) {
        Scene scene = getSceneByName(name);
        this.stage.setScene(scene);
    }

    public void showStage() {
        this.stage.show();
    }
}
