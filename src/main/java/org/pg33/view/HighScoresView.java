package org.pg33.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import org.pg33.controller.StageController;
import org.pg33.model.scores.HighScore;
import org.pg33.model.scores.HighScoresModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

/**
 * Class to control the layout/view of the High Scores Screen
 */
public class HighScoresView {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(HighScoresView.class);

    /**
     * FXML Button element for the Back button.
     */
    @FXML
    public Button buttonBack;
    @FXML
    private Pane highscoresScreen;
    @FXML
    private Label labelHighScoreName1;
    @FXML
    private Label labelHighScoreName2;
    @FXML
    private Label labelHighScoreName3;
    @FXML
    private Label labelHighScoreName4;
    @FXML
    private Label labelHighScoreName5;
    @FXML
    private Label labelHighScoreName6;
    @FXML
    private Label labelHighScoreName7;
    @FXML
    private Label labelHighScoreName8;
    @FXML
    private Label labelHighScoreName9;
    @FXML
    private Label labelHighScoreName10;
    @FXML
    private Label labelHighScoreScore1;
    @FXML
    private Label labelHighScoreScore2;
    @FXML
    private Label labelHighScoreScore3;
    @FXML
    private Label labelHighScoreScore4;
    @FXML
    private Label labelHighScoreScore5;
    @FXML
    private Label labelHighScoreScore6;
    @FXML
    private Label labelHighScoreScore7;
    @FXML
    private Label labelHighScoreScore8;
    @FXML
    private Label labelHighScoreScore9;
    @FXML
    private Label labelHighScoreScore10;
    @FXML
    private Label labelHighScoreType1;
    @FXML
    private Label labelHighScoreType2;
    @FXML
    private Label labelHighScoreType3;
    @FXML
    private Label labelHighScoreType4;
    @FXML
    private Label labelHighScoreType5;
    @FXML
    private Label labelHighScoreType6;
    @FXML
    private Label labelHighScoreType7;
    @FXML
    private Label labelHighScoreType8;
    @FXML
    private Label labelHighScoreType9;
    @FXML
    private Label labelHighScoreType10;


    /**
     * The instance of the StageController class used to control view classes.
     */
    private StageController stageController;

    /**
     * Updates the High Score Labels for Name and Score from the provided HighScores Array
     *
     * @param highScores An ArrayList which contains HighScore Objects
     */
    public void updateHighScores(ArrayList<HighScore> highScores) {
        this.labelHighScoreName1.setText(String.valueOf(highScores.get(0).name()));
        this.labelHighScoreName2.setText(String.valueOf(highScores.get(1).name()));
        this.labelHighScoreName3.setText(String.valueOf(highScores.get(2).name()));
        this.labelHighScoreName4.setText(String.valueOf(highScores.get(3).name()));
        this.labelHighScoreName5.setText(String.valueOf(highScores.get(4).name()));
        this.labelHighScoreName6.setText(String.valueOf(highScores.get(5).name()));
        this.labelHighScoreName7.setText(String.valueOf(highScores.get(6).name()));
        this.labelHighScoreName8.setText(String.valueOf(highScores.get(7).name()));
        this.labelHighScoreName9.setText(String.valueOf(highScores.get(8).name()));
        this.labelHighScoreName10.setText(String.valueOf(highScores.get(9).name()));
        this.labelHighScoreScore1.setText(String.valueOf(highScores.get(0).score()));
        this.labelHighScoreScore2.setText(String.valueOf(highScores.get(1).score()));
        this.labelHighScoreScore3.setText(String.valueOf(highScores.get(2).score()));
        this.labelHighScoreScore4.setText(String.valueOf(highScores.get(3).score()));
        this.labelHighScoreScore5.setText(String.valueOf(highScores.get(4).score()));
        this.labelHighScoreScore6.setText(String.valueOf(highScores.get(5).score()));
        this.labelHighScoreScore7.setText(String.valueOf(highScores.get(6).score()));
        this.labelHighScoreScore8.setText(String.valueOf(highScores.get(7).score()));
        this.labelHighScoreScore9.setText(String.valueOf(highScores.get(8).score()));
        this.labelHighScoreScore10.setText(String.valueOf(highScores.get(9).score()));
        this.labelHighScoreType1.setText(String.valueOf(highScores.get(0).type()));
        this.labelHighScoreType2.setText(String.valueOf(highScores.get(1).type()));
        this.labelHighScoreType3.setText(String.valueOf(highScores.get(2).type()));
        this.labelHighScoreType4.setText(String.valueOf(highScores.get(3).type()));
        this.labelHighScoreType5.setText(String.valueOf(highScores.get(4).type()));
        this.labelHighScoreType6.setText(String.valueOf(highScores.get(5).type()));
        this.labelHighScoreType7.setText(String.valueOf(highScores.get(6).type()));
        this.labelHighScoreType8.setText(String.valueOf(highScores.get(7).type()));
        this.labelHighScoreType9.setText(String.valueOf(highScores.get(8).type()));
        this.labelHighScoreType10.setText(String.valueOf(highScores.get(9).type()));
        logger.info("HighScores Updated.");
    }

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
     * Method to instruct the StageController to change the scene back to the Main Menu
     */
    public void backToMainMenu() {
        logger.debug("Stage Controller change scene from HighScores to: MainMenu");
        stageController.changeScreenTo("MainMenu");
    }

    /**
     * Method to Return to the Main Menu, and get user to confirm whether to save the High Scores to a json file or not.
     *
     * @param actionEvent The actionEvent produced by the FXML Element
     */
    public void backButtonClicked(ActionEvent actionEvent) {
        HighScoresModel.getInstance().saveHighScores();
        backToMainMenu();
    }

    public void ResetButtonClicked(ActionEvent actionEvent) {
        HighScoresModel.getInstance().resetHighScores();
        this.stageController.highScoresView.updateHighScores(HighScoresModel.getInstance().getHighScores());
    }

    /**
     * This method is return this HighScoresView for other classes to utilise.
     *
     * @return This HighScoresView
     */
    public HighScoresView getHighScoresView() {
        return this;
    }
}
