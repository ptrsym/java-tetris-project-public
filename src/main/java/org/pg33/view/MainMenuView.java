package org.pg33.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Pane;
import org.pg33.controller.StageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class to control the layout/view of the Main Menu Screen
 */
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
    @FXML
    private Pane mainMenuScreen;

    /**
     * FXML Button element for the Back button.
     */
    @FXML
    private Button buttonPlay;
    /**
     * FXML Button element for the Back button.
     */
    @FXML
    private Button buttonHighScores;
    /**
     * FXML Button element for the Back button.
     */
    @FXML
    private Button buttonSettings;
    /**
     * FXML Button element for the Back button.
     */
    @FXML
    private Button buttonExit;
    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;

    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * <br>
     *
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    /**
     * This Method instructs the StageController to change the scene to the Game Screen, and the GameController to Initialise a new game.
     * <br><br>
     *
     * @param actionEvent The actionEvent produced by the buttonPlay FXML button element in MainMenu.fxml.
     */
    public void playGame(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Game");
        this.stageController.gameController.initGame();
//        this.stageController.changeScreenTo("Game");
    }

    /**
     * This Method instructs the StageController to change the scene to the Settings Screen.
     * <br><br>
     *
     * @param actionEvent The actionEvent produced by the buttonSettings FXML button element in MainMenu.fxml.
     */
    public void changeToSettings(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Settings");
        this.stageController.changeScreenTo("Settings");
    }

    /**
     * This Method instructs the StageController to change the scene to the High Scores Screen.
     * <br><br>
     *
     * @param actionEvent The actionEvent produced by the buttonHighScores FXML button element in MainMenu.fxml.
     */
    public void changeToHighScores(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: HighScores");
        this.stageController.changeScreenTo("HighScores");
    }

    /**
     * This Method Will confirm if the user want to exit the game, before exiting.
     * <br><br>
     *
     * @param actionEvent The actionEvent produced by the buttonExit FXML button element in MainMenu.fxml.
     */
    public void exitGame(ActionEvent actionEvent) {
        logger.debug("Exit Game?");
        stageController.exitConfirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                logger.debug("Exit Game: Yes");
                Platform.exit();
            }
        });
    }
}
