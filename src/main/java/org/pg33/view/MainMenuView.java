package org.pg33.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import org.pg33.controller.StageController;
import org.pg33.model.scores.HighScoresModel;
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

    //Variables: Local FXML - Linked to the elements with the same fx:id in the MainMEnu.fxml file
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


    //Variables: Object
    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;


    //Constructors
    /**
     * This method is used to inject the StageController into the instance of this class, allowing it to access it to change screens etc.
     * @param stageController This is the main application StageController
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }


    //Methods: Logic - Triggered by FXML Elements
    /**
     * This Method instructs the StageController to change the scene to the Game Screen, and the GameController to Initialise a new game.
     * @param actionEvent The actionEvent produced by the buttonPlay FXML button element in MainMenu.fxml.
     */
    public void playGame(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Game");
        this.stageController.gameController.initGame();
    }

    /**
     * This Method instructs the StageController to change the scene to the Settings Screen.
     * @param actionEvent The actionEvent produced by the buttonSettings FXML button element in MainMenu.fxml.
     */
    public void changeToSettings(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: Settings");
        this.stageController.changeScreenTo("Settings");
    }

    /**
     * This Method instructs the StageController to change the scene to the High Scores Screen.
     * <p>
     * The High Scores are updated from the values in the HighScores Model before changing screens.
     * @param actionEvent The actionEvent produced by the buttonHighScores FXML button element in MainMenu.fxml.
     */
    public void changeToHighScores(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from MainMenu to: HighScores");
        this.stageController.highScoresView.updateHighScores(HighScoresModel.getInstance().getHighScores());
        this.stageController.changeScreenTo("HighScores");
    }

    /**
     * This Method Will confirm if the user want to exit the game, before exiting.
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
