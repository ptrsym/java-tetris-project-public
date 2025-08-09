package org.pg33.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SettingsController {
    static final Logger logger = LoggerFactory.getLogger(SettingsController.class);
    public Button buttonBack;

    private StageController stageController;

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    //Member FXML onAction Functions
    @FXML
    public void backToMainMenu(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from Settings to: MainMenu");
        stageController.changeSceneTo("MainMenu");
    }

    // TODO: add getters for each setting or method to change/update that need to be updated by them
}
