package org.pg33.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.pg33.Tetris;
import org.pg33.ui.StageController;
import javafx.scene.Scene;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;

public class MainMenuController {
    static final Logger logger = LoggerFactory.getLogger(MainMenuController.class);
//    @FXML private Button buttonPlay;
    private StageController stageController;

    public Scene sceneMainMenu;

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }
    public void playGame(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Game");
        this.stageController.changeSceneTo("Game");
    }

    public void changeToConfiguration(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Settings");
        this.stageController.changeSceneTo("Settings");
    }
}
