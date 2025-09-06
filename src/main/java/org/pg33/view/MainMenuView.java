package org.pg33.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonType;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainMenuView {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(MainMenuView.class);

    private StageController stageController;

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }
    public void playGame(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Game");
        this.stageController.changeSceneTo("Game");
        this.stageController.gameController.initGame();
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
        logger.debug("Exit Game?");
        stageController.exitConfirmation.showAndWait().ifPresent( response -> {
            if (response == ButtonType.YES) {
                logger.debug("Exit Game: Yes");
                Platform.exit();
            }
        });
    }
}
