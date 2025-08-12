package org.pg33.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.*;
import org.pg33.model.Settings;
import org.pg33.util.GameLoop;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.pg33.model.Tetromino;
import org.pg33.util.TetrominoFactory;

import static javafx.scene.layout.Priority.ALWAYS;


public class GameController extends ConfigurationController
{
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    //    public StackPane startScreen;
    private StageController stageController;

    // Settings are saved to the settings instance in settings controller and can be accessed using getters
    private final Settings settings = Settings.getInstance();

    @FXML public TextField enterNameField;
    @FXML private GridPane gameGrid;

    //FXML access to scene components
    @FXML private StackPane gameGridFrame;

    //Member Variables / fields
    private Tetromino currentTetromino; // Currently falling piece
    private Tetromino nextTetromino; // next piece to spawn
    private int[][] boardState; // 2D array representing the game board state
    private GameLoop gameLoop;
    public Tetromino getCurrentTetromino() {
        return currentTetromino;
    }

    @FXML
    private void initialize() {
        logger.debug("GameController initialized starting game");
        initGame(); //
    }

    //Member Functions
    public void initGame()
    {
        //Config game
        reconfigureGridPane();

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

        // Get the shape and position of the current Tetromino
        int[][] shape = currentTetromino.getShape();
        int x = currentTetromino.getX();
        int y = currentTetromino.getY();
        String shapeName = currentTetromino.getShapeName(); // gets colour from the tetromino class


        // Render the Tetromino on the grid idk if this will work honestly??!
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
                    Pane block = new Pane();
                    block.getStyleClass().add(shapeName);
                    gameGrid.add(block, x + col, y + row);
                }
            }
        }
        gameGrid.setGridLinesVisible(true);
    }

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    public void reconfigureGridPane()
    {
        //Begin reconfigure game grid, remove old grid and add required number of rows/cols
        gameGridFrame.getChildren().clear();                // Removes existing game gameGrid
        this.gameGrid = new GridPane();                     // Creates new gameGrid
        gameGrid.getStyleClass().add("grid-background");    // Add CSS class to style grid
        gameGrid.setGridLinesVisible(true);                 // Show grid lines

        //Init new rows/cols
        int numCols = settings.getFieldSize();
        int numRows =  numCols * 2; // Height always double width TODO: separate options for height and width?

        //Apply new grid rows and cols config
        for (int i = 0; i < numCols; i++)
        {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / numCols);
            col.setHgrow(ALWAYS);
            gameGrid.getColumnConstraints().add(col);
        }
        for (int i = 0; i < numRows; i++)
        {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / numRows);
            row.setVgrow(ALWAYS);
            gameGrid.getRowConstraints().add(row);
        }

        gameGridFrame.getChildren().add(gameGrid); // Add new grid to screen inside the gameGridFrame StackPane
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
        setScreenVisibliity("start", false);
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
        // E.G. pauseScreen=pause, gameoverScreen=gameover, newhighscoreScreen=newhighscore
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
        setScreenVisibliity("start", true);
        enterNameField.setText(null);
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
        gameLoop.stop();
        setScreenVisibliity("gameover", false);
        setScreenVisibliity("start", true);
//        enterNameField.setText(null);
        initGame();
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

    public void newBlock(ActionEvent actionEvent) {
        logger.debug("Clicked New Block Button");
        showTetromino();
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
