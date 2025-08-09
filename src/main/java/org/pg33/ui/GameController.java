package org.pg33.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameController extends ConfigurationController
{
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    private StageController stageController;

    //FXML access to scene components
    @FXML private GridPane gameGrid;

    //Member Variables
    //private Tetrimino Block = new Tetrimino(); TODO: Add block functionality

    //Member Functions
    public void initGame()
    {
        //Config game
        reconfigureGridPane();

        //TODO: Spawn first block

        //TODO: Spawn preview block

        //TODO: Begin clock
        processTick();
    }

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    public void reconfigureGridPane()
    {
        //Begin reconfigure of rows/cols by clearing old
        gameGrid.getColumnConstraints().clear();
        gameGrid.getRowConstraints().clear();

        //Init new rows/cols
        int numCols =  10;   //config.getWidth();    TODO: Have configurationController object initialised in main for access here
        int numRows =  20;   //config.getHeight();   TODO: Have configurationController object initialised in main for access here

        //Apply new grid config
        for (int i = 0; i < numCols; i++)
        {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / numCols);
            gameGrid.getColumnConstraints().add(col);
        }
        for (int i = 0; i < numRows; i++)
        {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / numRows);
            gameGrid.getRowConstraints().add(row);
        }
    }

    public void processTick()
    {
        //TODO: Add gameState processing
    }

    //Member FXML onAction Functions
    @FXML
    public void exitGame(ActionEvent actionEvent) {
        logger.debug("Exit Game.");
        Platform.exit();
    }

    private void blurGameScreen(Boolean mode) {
        if (mode) {
            stageController.getScene().lookup("#gameScreen").setEffect(new BoxBlur());
        } else {
            stageController.getScene().lookup("#gameScreen").setEffect(null);
        }
    }

    private void setScreenVisibliity(String screen, Boolean mode) {
        // fx:id of screen pane need to follow "{nameofscreenlowercase}Screen"
        // E.G. pauseScreen
        String lookup = "#" + screen + "Screen";
        stageController.getScene().lookup(lookup).setVisible(mode);
    }

    public void quitToMainMenu(ActionEvent actionEvent) {
        logger.debug("Stage Controller change scene from Game to: MainMenu");
        blurGameScreen(false);
        setScreenVisibliity("pause", false);
        setScreenVisibliity("gameover", false);
        stageController.changeSceneTo("MainMenu");
    }

    public void resumeGame(ActionEvent actionEvent) {
        logger.debug("Resume Game.");
        blurGameScreen(false);
        setScreenVisibliity("pause", false);

    }

    public void restartGame(ActionEvent actionEvent) {
        logger.debug("Restart Game.");
        blurGameScreen(false);
        setScreenVisibliity("gameover", false);
    }

    public void pauseGame(ActionEvent actionEvent) {
        logger.debug("Game Paused");
        blurGameScreen(true);
        setScreenVisibliity("pause", true);
    }

    public void gameOver(ActionEvent actionEvent) {
        logger.debug("Game Over!");
        blurGameScreen(true);
        setScreenVisibliity("gameover", true);
    }
}
