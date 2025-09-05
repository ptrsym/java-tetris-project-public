package org.pg33.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.pg33.controller.StageController;
import org.pg33.model.scores.HighScoresModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class HighScoresView extends HighScoresModel implements Initializable {
    /*
        Controller the HighScores Screen and Table
        Loads High Scores either from Tetris-HighScores.json file in Resources or Same Directory as .jar file if it exists
        Controls adding new High Scores and Updating the High Scores Table
     */
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(HighScoresView.class);

    /*
        StringProperty classes are used to update the Labels Text value after the App has started, otherwise they can't be updated
        These StringProperty Properties are bound to the Label Elements on Initialization
     */
    private final StringProperty textHighScoreName0 = new SimpleStringProperty(this, "textHighScoreName0", "Name0");
    private final StringProperty textHighScoreName1 = new SimpleStringProperty(this, "textHighScoreName1", "Name1");
    private final StringProperty textHighScoreName2 = new SimpleStringProperty(this, "textHighScoreName2", "Name2");
    private final StringProperty textHighScoreName3 = new SimpleStringProperty(this, "textHighScoreName3", "Name3");
    private final StringProperty textHighScoreName4 = new SimpleStringProperty(this, "textHighScoreName4", "Name4");
    private final StringProperty textHighScoreName5 = new SimpleStringProperty(this, "textHighScoreName5", "Name5");
    private final StringProperty textHighScoreName6 = new SimpleStringProperty(this, "textHighScoreName6", "Name6");
    private final StringProperty textHighScoreName7 = new SimpleStringProperty(this, "textHighScoreName7", "Name7");
    private final StringProperty textHighScoreName8 = new SimpleStringProperty(this, "textHighScoreName8", "Name8");
    private final StringProperty textHighScoreName9 = new SimpleStringProperty(this, "textHighScoreName9", "Name9");
    private final StringProperty textHighScoreScore0 = new SimpleStringProperty(this, "textHighScoreScore0", "Score0");
    private final StringProperty textHighScoreScore1 = new SimpleStringProperty(this, "textHighScoreScore1", "Score1");
    private final StringProperty textHighScoreScore2 = new SimpleStringProperty(this, "textHighScoreScore2", "Score2");
    private final StringProperty textHighScoreScore3 = new SimpleStringProperty(this, "textHighScoreScore3", "Score3");
    private final StringProperty textHighScoreScore4 = new SimpleStringProperty(this, "textHighScoreScore4", "Score4");
    private final StringProperty textHighScoreScore5 = new SimpleStringProperty(this, "textHighScoreScore5", "Score5");
    private final StringProperty textHighScoreScore6 = new SimpleStringProperty(this, "textHighScoreScore6", "Score6");
    private final StringProperty textHighScoreScore7 = new SimpleStringProperty(this, "textHighScoreScore7", "Score7");
    private final StringProperty textHighScoreScore8 = new SimpleStringProperty(this, "textHighScoreScore8", "Score8");
    private final StringProperty textHighScoreScore9 = new SimpleStringProperty(this, "textHighScoreScore9", "Score9");

    // FXML elements from HighScores.fxml
    @FXML
    public Button buttonBack;
    @FXML
    Label labelHighScoreName0;
    @FXML
    Label labelHighScoreName1;
    @FXML
    Label labelHighScoreName2;
    @FXML
    Label labelHighScoreName3;
    @FXML
    Label labelHighScoreName4;
    @FXML
    Label labelHighScoreName5;
    @FXML
    Label labelHighScoreName6;
    @FXML
    Label labelHighScoreName7;
    @FXML
    Label labelHighScoreName8;
    @FXML
    Label labelHighScoreName9;
    @FXML
    Label labelHighScoreScore0;
    @FXML
    Label labelHighScoreScore1;
    @FXML
    Label labelHighScoreScore2;
    @FXML
    Label labelHighScoreScore3;
    @FXML
    Label labelHighScoreScore4;
    @FXML
    Label labelHighScoreScore5;
    @FXML
    Label labelHighScoreScore6;
    @FXML
    Label labelHighScoreScore7;
    @FXML
    Label labelHighScoreScore8;
    @FXML
    Label labelHighScoreScore9;

    private StageController stageController;

    public HighScoresView() throws NoSuchFieldException, IllegalAccessException {
    }

    public void updateHighScores() {
        /*
            Updates the High Score Labels for Name and Score from the HighScores Array

            Change to // To: setTextHighScoreScore0(Long.toString(highScores.get(0).score())); if adding new record
            and setTextHighScoreName0(highScores.get(0).name());
            Because they no longer exist
         */
        logger.debug("Update High Scores table.");
        setTextHighScoreName0(highScores.get(0).name());
        setTextHighScoreName1(highScores.get(1).name());
        setTextHighScoreName2(highScores.get(2).name());
        setTextHighScoreName3(highScores.get(3).name());
        setTextHighScoreName4(highScores.get(4).name());
        setTextHighScoreName5(highScores.get(5).name());
        setTextHighScoreName6(highScores.get(6).name());
        setTextHighScoreName7(highScores.get(7).name());
        setTextHighScoreName8(highScores.get(8).name());
        setTextHighScoreName9(highScores.get(9).name());
        setTextHighScoreScore0(Long.toString(highScores.get(0).score()));
        setTextHighScoreScore1(Long.toString(highScores.get(1).score()));
        setTextHighScoreScore2(Long.toString(highScores.get(2).score()));
        setTextHighScoreScore3(Long.toString(highScores.get(3).score()));
        setTextHighScoreScore4(Long.toString(highScores.get(4).score()));
        setTextHighScoreScore5(Long.toString(highScores.get(5).score()));
        setTextHighScoreScore6(Long.toString(highScores.get(6).score()));
        setTextHighScoreScore7(Long.toString(highScores.get(7).score()));
        setTextHighScoreScore8(Long.toString(highScores.get(8).score()));
        setTextHighScoreScore9(Long.toString(highScores.get(9).score()));
        logger.info("HighScores Updated.");
    }

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    //Member FXML onAction Functions
    @FXML
    public void backToMainMenu(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from HighScores to: MainMenu");
        stageController.changeSceneTo("MainMenu");
    }

    public void initialize(URL location, ResourceBundle resources) {
        /*
            Create bindings between the labels for High Score Names and Scores to be able to update them
            when new High Scores are added.
            The text for the Label elements are bound to the text function matching their name
        */
        labelHighScoreName0.textProperty().bind(textHighScoreName0);
        labelHighScoreName1.textProperty().bind(textHighScoreName1);
        labelHighScoreName2.textProperty().bind(textHighScoreName2);
        labelHighScoreName3.textProperty().bind(textHighScoreName3);
        labelHighScoreName4.textProperty().bind(textHighScoreName4);
        labelHighScoreName5.textProperty().bind(textHighScoreName5);
        labelHighScoreName6.textProperty().bind(textHighScoreName6);
        labelHighScoreName7.textProperty().bind(textHighScoreName7);
        labelHighScoreName8.textProperty().bind(textHighScoreName8);
        labelHighScoreName9.textProperty().bind(textHighScoreName9);
        labelHighScoreScore0.textProperty().bind(textHighScoreScore0);
        labelHighScoreScore1.textProperty().bind(textHighScoreScore1);
        labelHighScoreScore2.textProperty().bind(textHighScoreScore2);
        labelHighScoreScore3.textProperty().bind(textHighScoreScore3);
        labelHighScoreScore4.textProperty().bind(textHighScoreScore4);
        labelHighScoreScore5.textProperty().bind(textHighScoreScore5);
        labelHighScoreScore6.textProperty().bind(textHighScoreScore6);
        labelHighScoreScore7.textProperty().bind(textHighScoreScore7);
        labelHighScoreScore8.textProperty().bind(textHighScoreScore8);
        labelHighScoreScore9.textProperty().bind(textHighScoreScore9);
        logger.debug("Label bindings for HighScores names and scores added.");
        updateHighScores();
    }

    // Member Functions for binding label text to the value of the StringProperty of the same name
    public StringProperty textHighScoreName0Property() {
        return textHighScoreName0;
    }

    public StringProperty textHighScoreName1Property() {
        return textHighScoreName1;
    }

    public StringProperty textHighScoreName2Property() {
        return textHighScoreName2;
    }

    public StringProperty textHighScoreName3Property() {
        return textHighScoreName3;
    }

    public StringProperty textHighScoreName4Property() {
        return textHighScoreName4;
    }

    public StringProperty textHighScoreName5Property() {
        return textHighScoreName5;
    }

    public StringProperty textHighScoreName6Property() {
        return textHighScoreName6;
    }

    public StringProperty textHighScoreName7Property() {
        return textHighScoreName7;
    }

    public StringProperty textHighScoreName8Property() {
        return textHighScoreName8;
    }

    public StringProperty textHighScoreName9Property() {
        return textHighScoreName9;
    }

    public StringProperty textHighScoreScore0Property() {
        return textHighScoreScore0;
    }

    public StringProperty textHighScoreScore1Property() {
        return textHighScoreScore1;
    }

    public StringProperty textHighScoreScore2Property() {
        return textHighScoreScore2;
    }

    public StringProperty textHighScoreScore3Property() {
        return textHighScoreScore3;
    }

    public StringProperty textHighScoreScore4Property() {
        return textHighScoreScore4;
    }

    public StringProperty textHighScoreScore5Property() {
        return textHighScoreScore5;
    }

    public StringProperty textHighScoreScore6Property() {
        return textHighScoreScore6;
    }

    public StringProperty textHighScoreScore7Property() {
        return textHighScoreScore7;
    }

    public StringProperty textHighScoreScore8Property() {
        return textHighScoreScore8;
    }

    public StringProperty textHighScoreScore9Property() {
        return textHighScoreScore9;
    }


    // StringProperties getters and setters for High Score Name and Score Labels
    public String getTextHighScoreName0() {
        return textHighScoreName0.getValue();
    }

    public void setTextHighScoreName0(String value) {
        textHighScoreName0Property().setValue(value);
    }

    public String getTextHighScoreName1() {
        return textHighScoreName1.getValue();
    }

    public void setTextHighScoreName1(String value) {
        textHighScoreName1Property().setValue(value);
    }

    public String getTextHighScoreName2() {
        return textHighScoreName2.getValue();
    }

    public void setTextHighScoreName2(String value) {
        textHighScoreName2Property().setValue(value);
    }

    public String getTextHighScoreName3() {
        return textHighScoreName3.getValue();
    }

    public void setTextHighScoreName3(String value) {
        textHighScoreName3Property().setValue(value);
    }

    public String getTextHighScoreName4() {
        return textHighScoreName4.getValue();
    }

    public void setTextHighScoreName4(String value) {
        textHighScoreName4Property().setValue(value);
    }

    public String getTextHighScoreName5() {
        return textHighScoreName5.getValue();
    }

    public void setTextHighScoreName5(String value) {
        textHighScoreName5Property().setValue(value);
    }

    public String getTextHighScoreName6() {
        return textHighScoreName6.getValue();
    }

    public void setTextHighScoreName6(String value) {
        textHighScoreName6Property().setValue(value);
    }

    public String getTextHighScoreName7() {
        return textHighScoreName7.getValue();
    }

    public void setTextHighScoreName7(String value) {
        textHighScoreName7Property().setValue(value);
    }

    public String getTextHighScoreName8() {
        return textHighScoreName8.getValue();
    }

    public void setTextHighScoreName8(String value) {
        textHighScoreName8Property().setValue(value);
    }

    public String getTextHighScoreName9() {
        return textHighScoreName9.getValue();
    }

    public void setTextHighScoreName9(String value) {
        textHighScoreName9Property().setValue(value);
    }

    public String getTextHighScoreScore0() {
        return textHighScoreScore0.getValue();
    }

    public void setTextHighScoreScore0(String value) {
        textHighScoreScore0Property().setValue(value);
    }

    public String getTextHighScoreScore1() {
        return textHighScoreScore1.getValue();
    }

    public void setTextHighScoreScore1(String value) {
        textHighScoreScore1Property().setValue(value);
    }

    public String getTextHighScoreScore2() {
        return textHighScoreScore2.getValue();
    }

    public void setTextHighScoreScore2(String value) {
        textHighScoreScore2Property().setValue(value);
    }

    public String getTextHighScoreScore3() {
        return textHighScoreScore3.getValue();
    }

    public void setTextHighScoreScore3(String value) {
        textHighScoreScore3Property().setValue(value);
    }

    public String getTextHighScoreScore4() {
        return textHighScoreScore4.getValue();
    }

    public void setTextHighScoreScore4(String value) {
        textHighScoreScore4Property().setValue(value);
    }

    public String getTextHighScoreScore5() {
        return textHighScoreScore5.getValue();
    }

    public void setTextHighScoreScore5(String value) {
        textHighScoreScore5Property().setValue(value);
    }

    public String getTextHighScoreScore6() {
        return textHighScoreScore6.getValue();
    }

    public void setTextHighScoreScore6(String value) {
        textHighScoreScore6Property().setValue(value);
    }

    public String getTextHighScoreScore7() {
        return textHighScoreScore7.getValue();
    }

    public void setTextHighScoreScore7(String value) {
        textHighScoreScore7Property().setValue(value);
    }

    public String getTextHighScoreScore8() {
        return textHighScoreScore8.getValue();
    }

    public void setTextHighScoreScore8(String value) {
        textHighScoreScore8Property().setValue(value);
    }

    public String getTextHighScoreScore9() {
        return textHighScoreScore9.getValue();
    }

    public void setTextHighScoreScore9(String value) {
        textHighScoreScore9Property().setValue(value);
    }
}
