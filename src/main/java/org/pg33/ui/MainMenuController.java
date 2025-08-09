package org.pg33.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainMenuController {
    static final Logger logger = LoggerFactory.getLogger(MainMenuController.class);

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

    public void changeToSettings(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Settings");
        this.stageController.changeSceneTo("Settings");
    }

    public void changeToHighScores(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: HighScores");
        this.stageController.changeSceneTo("HighScores");
    }

    public void exitGame(ActionEvent actionEvent) {
        logger.debug("Exit Game.");
        Platform.exit();
    }
}
