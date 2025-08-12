package org.pg33.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;

import org.pg33.util.GameLoop;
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

    //Member Variables / fields
    private Tetromino currentTetromino; // Currently falling piece
    private Tetromino nextTetromino; // next piece to spawn
    private int[][] boardState; // 2D array representing the game board state
    private Rectangle[][] visualBlocks;  // visual rectangles for each board position
    private GameLoop gameLoop;
    public Tetromino getCurrentTetromino() {
        return currentTetromino;
    }

    @FXML
    private void initialize() {
        logger.debug("GameController initialized starting game");
        initGame();
    }

    //Member Functions
    public void initGame()
    {
        //Config game
        reconfigureGridPane();
        //Initialize board state 
        boardState = new int[20][10]; // 20 rows, 10 columns

        //Spawn first block
        currentTetromino = TetrominoFactory.createRandomTetromino();

        //Show current tetromino on screen
        showTetromino();

        gameLoop = new GameLoop(this);
        //TODO: Spawn preview block
        processTick();
    }
    public void showTetromino() {
        // check if theres a grid and a tetromino if either is missing stop and log warning.
        if (currentTetromino == null || gameGrid == null) {
            logger.warn("Cannot display Tetromino: currentTetromino or gameGrid is null.");
            return;
        }

        // Clear previous visual blocks
        gameGrid.getChildren().clear();

        // Get the shape and position of the current Tetromino
        int[][] shape = currentTetromino.getShape();
        int x = currentTetromino.getX();
        int y = currentTetromino.getY();
        String color = currentTetromino.getColor(); // gets colour from the tetromino class 


        // Render the Tetromino on the grid idk if this will work honestly??!
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
                    Rectangle block = new Rectangle();
                    block.widthProperty().bind(gameGrid.widthProperty().divide(10).subtract(2)); // each block takes up 1/10th of the grid width
                    block.heightProperty().bind(gameGrid.heightProperty().divide(20).subtract(2)); // each block takes up 1/20th of the grid height
                    block.setFill(Color.valueOf(color));            // set color 
                    gameGrid.add(block, x + col, y + row);
                }
            }
        }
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
        gameLoop.start();
    }

    public void startGame() {
        gameLoop.start();
        gameLoop.resume();

        stageController.getScene().setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT -> moveLeft();
                case RIGHT -> moveRight();
                case DOWN -> moveDown();
                case UP -> rotate();
            }
        });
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
            gameLoop.pause();
        } else {
            stageController.getScene().lookup("#gameScreen").setEffect(null);
            gameLoop.resume();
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
        gameLoop.reset();
        gameLoop.stop();
        stageController.changeSceneTo("MainMenu");
    }

    public void resumeGame(ActionEvent actionEvent) {
        // Unblur Game screen and hide pause menu
        logger.debug("Resume Game.");
        blurGameScreen(false);
        setScreenVisibliity("pause", false);

    }

    public void restartGame(ActionEvent actionEvent) {
        // Click button to start a new game of Tetris with the same settings as before
        // TODO: trigger clearing everything game related back to new game settings
        logger.debug("Restart Game.");
        blurGameScreen(false);
        gameLoop.reset();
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

    private void moveLeft() {
        currentTetromino.moveLeft();
        showTetromino();
    }

    private void moveRight() {
        currentTetromino.moveRight();
        showTetromino();
    }

    private void moveDown() {
        currentTetromino.moveDown();
        showTetromino();
    }

    private void rotate() {
        currentTetromino.rotateClockwise();
        showTetromino();
    }



}
