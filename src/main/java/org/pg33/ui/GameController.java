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

import org.pg33.model.Tetromino;
import org.pg33.util.TetrominoFactory;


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
        // Unblur game screen and hide pause and game over screen
        // TODO: trigger clearing everything game related back to new game settings?
        //  or leave this to be done before starting a new game? Initialise all game settings before starting game?
        logger.debug("Stage Controller change scene from Game to: MainMenu");
        blurGameScreen(false);
        setScreenVisibliity("pause", false);
        setScreenVisibliity("gameover", false);
        stageController.changeSceneTo("MainMenu");
    }

    public void resumeGame(ActionEvent actionEvent) {
        // Unblur Game screen and hide pause menu
        // TODO: trigger game clock to start again
        logger.debug("Resume Game.");
        blurGameScreen(false);
        setScreenVisibliity("pause", false);

    }

    public void restartGame(ActionEvent actionEvent) {
        // Click button to start a new game of Tetris with the same settings as before
        // TODO: trigger clearing everything game related back to new game settings
        logger.debug("Restart Game.");
        blurGameScreen(false);
        setScreenVisibliity("gameover", false);
    }

    public void pauseGame(ActionEvent actionEvent) {
        // show the pause menu and blur the game screen behind it
        // TODO: trigger game clock to stop
        logger.debug("Game Paused");
        blurGameScreen(true);
        setScreenVisibliity("pause", true);
    }

    public void gameOver(ActionEvent actionEvent) {
        // show the game over menu and blur the game screen behind it
        // TODO: add New Highscore screen on game over screen that allows entering name and OK button to add it
        logger.debug("Game Over!");
        blurGameScreen(true);
        setScreenVisibliity("gameover", true);
    }
}
