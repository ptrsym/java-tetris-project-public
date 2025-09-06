package org.pg33.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.pg33.model.SettingsModel;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.model.tetromino.TetrominoFactory;
import org.pg33.view.GameView;
import org.pg33.view.HighScoresView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Class to control the active Game
 */
public class GameController extends ConfigurationController {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    public final HighScoresModel highScoresModel = HighScoresModel.getInstance();
    // Settings are saved to the settings instance in settings controller and can be accessed using getters
    private final SettingsModel settingsModel = SettingsModel.getInstance();

    private StageController stageController;
    private GameView gameView;
    private HighScoresView highScoresView;

    //Member Variables / fields
    private ArrayList<Tetromino> tetrominos; // Currently created Tetromino pieces, [0] is active piece, [1] is next piece
    private TimeController timeController;
    private GameScoreModel currentScore;
    private Integer linesCleared; //
    private GameGrid gameGrid;

    public Tetromino getActiveTetromino() {
        // returns the active Tetromino controllable by the player
        return tetrominos.getFirst();
    }

    public Tetromino getNextTetromino() {
        // returns the next Tetromino shown in the Next Block Grid
        return tetrominos.get(1);
    }

    @FXML
    private void initialize() {
        logger.debug("GameController initialized starting game");
        initGame(); //
    }

    /**
     * This Method setups up the initial setup for a new game.
     */
    public void initGame() {
        // Reset gameLoop
        timeController = new TimeController(this);

        // Reset Scores, Lines Cleared and Labels to 0
        currentScore = new GameScoreModel();
        linesCleared = 0;

        // Initialise the tetrominos array and Spawn active block and next block
        tetrominos = new ArrayList<>();
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth())); // will be [0]
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth())); // will be [1]

        //Config game
        highScoresView = stageController.highScoresView.getHighScoresView();
        gameView = stageController.gameView.getGameView();
        gameView.injectGameController(this);
        gameView.initGame();
        gameGrid = reconfigureGameGrid(); // Recreates the Game Grid and adds the active Tetromino to it
        reconfigureNextGrid(); // Recreates the next Block Grid and adds the next Tetromino to it
    }

    public void updateActiveTetrominoOnGrid(String direction) {
        /*
         *  Updates the Active Tetromino's current position on the grid in the direction given
         */

        Tetromino tetromino = getActiveTetromino();

        switch (direction) {
            case "start" -> {
            }
            case "down" -> {
                tetromino.setY(tetromino.getY());
                for (Pane block : tetromino.getShapePanes()) {
                    int currentRow = GridPane.getRowIndex(block);
                    GridPane.setRowIndex(block, currentRow + 1);
                }
            }
            case "left" -> {
                tetromino.setX(tetromino.getX());
                for (Pane block : tetromino.getShapePanes()) {
                    int currentCol = GridPane.getColumnIndex(block);
                    GridPane.setColumnIndex(block, currentCol - 1);
                }
            }
            case "right" -> {
                tetromino.setX(tetromino.getX());
                for (Pane block : tetromino.getShapePanes()) {
                    int currentCol = GridPane.getColumnIndex(block);
                    GridPane.setColumnIndex(block, currentCol + 1);
                }
            }
        }
        setGameGridFocus();
    }

    /**
     * Adds the StageController Class instance to this class to easily access it, and other Controller Classes
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    /**
     * This Method instructs the GameView class to Reconfigure the gameGrid for a next game.
     *
     * @return The GameGrid used for the current game
     */
    private GameGrid reconfigureGameGrid() {
        gameView.reconfigureGameGrid(settingsModel.getFieldWidth(), settingsModel.getFieldHeight(), getActiveTetromino()); // Recreates the Game Grid and adds the active Tetromino to it
        return gameView.getGameGrid();
    }

    /**
     * This Method instructs the GameView class to Reconfigure the nextGrid for a new next Tetromino.
     */
    private void reconfigureNextGrid() {
        gameView.reconfigureNextGrid(getNextTetromino()); // Recreates the next Block Grid and adds the next Tetromino to it
    }

    /**
     * This Method instructs the GameView to set focus on the  GameGrid to make keypresses not get missed.
     */
    private void setGameGridFocus() {
        gameView.getFocusGameGrid();
    }

    /**
     * This Method is called when the active Tetromino can't move down on the next down movement.
     * <br><br>
     * The clearFullRows Method is called to check if any rows are full, and clear them if so.<br>
     * Then the Tetromino's are cycled so the Current next Tetromino is moved to active and placed on the grid.
     * A new Next Tetromino is created and displayed in the Next Block Frame
     */
    public void setTetrominoPosition() {
        logger.info("Piece hit bottom or another piece - spawning new one.");
        clearFullRows(gameGrid.getGrid());
        newActiveTetromino();
    }

    public boolean checkCollision(int x, int y, int[][] shape) {
        /*
         *  Check if the Panes of the Active Tetromino collides with any existing gameGrid Panes or the gameGrid boundaries
         */
        for (int row = 0; row < shape.length; row++) {          // Loop through each row of the tetromino shape
            for (int col = 0; col < shape[row].length; col++) { // Loop through each column
                if (shape[row][col] != 0) {                     // Non-zero indicates a block
                    int gridX = x + col;                        // Calculate the grid X position where the block would land
                    int gridY = y + row;                        // Calculate the grid Y position where the block would land

                    // Check if the block is out of bounds or collides with existing blocks
                    if (gridX < 0 || gridX >= gameGrid.getGrid().getColumnCount() || gridY < 0 || gridY >= gameGrid.getGrid().getRowCount()) { // checks if the calcualted values are outside the visable game area
                        clearFullRows(gameGrid.getGrid());
                        return true; // Out of bounds
                    }
                    for (Node node : gameGrid.getGrid().getChildren()) {              // Loop through all nodes in the game grid
                        Integer nodeRow = GridPane.getRowIndex(node);       // get the row of the existing blocks on the grid
                        Integer nodeCol = GridPane.getColumnIndex(node);

                        if (getActiveTetromino().getShapePanes().contains(node)) {
                            continue; // Skip this node - it's part of the current piece
                        }
                        if (nodeRow != null && nodeRow == gridY && nodeCol != null && nodeCol == gridX) { // checks if the calculated position collides with an existing block
                            clearFullRows(gameGrid.getGrid());
                            return true; // Collision with existing block
                        }
                    }
                }
            }
        }
        return false; // No collision detected
    }

    private int findLowestFullRow(GridPane grid) {
        /*
         *  Checks gameGrid for Lowest full row and returns the row number
         */
        for (int row = gameGrid.getRows() - 1; row >= 0; row--) {
            int filledCells = 0;
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow == row) {
                    filledCells++;
                }
            }
            if (filledCells == gameGrid.getCols()) {
                return row;
            }
        }
        return -1;
    }

    private void clearRow(GridPane grid, int row) {
        /*
         *  Removes the all the placed block from the row number given
         */
        List<Node> toRemove = new ArrayList<>();
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow == row) {
                toRemove.add(node);
            }
        }
        grid.getChildren().removeAll(toRemove);
    }


    private void shiftRowsDown(GridPane grid, int clearedRow) {
        /*
         *  Moves all existing blocks on the gameGrid down to the row number given
         */
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow < clearedRow) {
                GridPane.setRowIndex(node, nodeRow + 1);
            }
        }
    }

    public void clearFullRows(GridPane grid) {
        /*
         *  Finds full rows and rows them
         *  Adds the score from the rows removed to the gameScore
         */

        int rowsCleared = 0;
        while (true) {
            int fullRow = findLowestFullRow(grid);
//                    if (fullRow == -1) break; // Wasn't sure if these were a required duplicate
//                    clearRow(grid, fullRow);  // or accidental duplicate
            if (fullRow == -1) break;
            rowsCleared += 1;
            clearRow(grid, fullRow);
            shiftRowsDown(grid, fullRow);
        }
        logger.debug("Rows Cleared: {}", rowsCleared);
        if (rowsCleared != 0) {
            currentScore.processScore(1000, rowsCleared);
            gameView.setCurrentScoreLabel(String.valueOf(currentScore.getScore()));
            logger.debug("Score Updated: {}", getCurrentScore());
            linesCleared += rowsCleared;
            gameView.setLinesClearedLabel(getLinesClearedString());
        }
    }

    /**
     * This Method Starts the game timer and Listens for key press events.
     * <br><br>
     * This is triggered from GameView.startGame() when the player clicks the Start Game button after entering their name.
     */
    public void startGame() {
        timeController.start();
        timeController.resume();

        stageController.getScene().setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT -> moveLeft();
                case RIGHT -> moveRight();
                case DOWN -> moveDown();
                case UP -> rotate();
                case P -> {
                    if (timeController.getPaused()) {
                        resumeGame();
                        gameView.resumeGame();
                    } else {
                        pauseGame();
                        gameView.pauseGame();
                    }
                }
                case SPACE -> drop();
            }
        });
        setGameGridFocus();
    }

    /**
     * This Method Stops and resets the game timer and triggers initialising a new game.
     * <br><br>
     * This is triggered from GameView.restartGame() when the player clicks the Restart Game button after Game Over.
     */
    public void restartGame() {
        timeController.stop();
        timeController.reset();
        initGame();
    }

    /**
     * This Method Pauses the game timer.
     * <br><br>
     * This is triggered from GameView.pauseGame() when the player clicks the Pause button, or presses the "P" key while the game is playing.
     */
    public void pauseGame() {
        timeController.pause();
    }

    /**
     * This Method Resumes the game timer.
     * <br><br>
     * This is triggered from GameView.resumeGame() when the player clicks the Resume Game button, or presses the "P" key while the game is paused.
     */
    public void resumeGame() {
        timeController.resume();
    }

    /**
     * This Method Stops and Resets the game timer and changes to the Main Menu Screen.
     * <br><br>
     * This is triggered from GameView.quitToMainMenu() when the player clicks "Yes" to confirm quitting the current game.
     */
    public void quitToMainMenu() {
        timeController.stop();
        timeController.reset();
        stageController.changeSceneTo("MainMenu");
    }


    /**
     * This Method Stops the Game Timer on game over.
     */
    public void gameOver() {
        timeController.stop();
    }

    /**
     * This Method adds the new High Score to the HighScores table.
     */
    public void newHighScoreGameOver() {
        String playerName = gameView.getPlayerNameLabel();
        int score = currentScore.getScore();
        logger.debug("New High Score by {}!!! but also, Game Over.", playerName);

        int position = highScoresModel.addHighScore(playerName, score);
        highScoresView.updateHighScores(highScoresModel.getHighScores());

        String scoreText;
        switch (position) {
            case 1: {
                scoreText = position + "st: " + score;
            }
            case 2: {
                scoreText = position + "nd: " + score;
            }
            case 3: {
                scoreText = position + "rd: " + score;
            }
            default: {
                scoreText = position + "th: " + score;
            }
        }
        gameView.setPlayerScoreLabel(scoreText);
        highScoresView.updateHighScores(highScoresModel.getHighScores());
    }

    /**
     * This Method triggers showing either the Game Over or New High Score Game Over screens.
     * <br><br>
     * The game check to see if the current game score is higher than any existing High Score.<br>
     * If so, the score will be added and the New High Score Screen will be shown.<br>
     * If not, Game Over Screen will be shown.
     */
    public void endGame() {
        // TODO: Travel back in time and prevent Thanos from getting the Infinity Stones
        if (highScoresModel.checkHighScore(currentScore.getScore())) {
            newHighScoreGameOver();
            gameOver();
            gameView.gameOver(true);
        } else {
            gameOver();
            gameView.gameOver(false);
        }
    }

    /**
     * This Method removes the current active Tetromino and cycles the next to active.
     * <br><br>
     * It also triggers the creation of a new Next Tetromino.
     */
    public void newActiveTetromino() {
        // Remove the current activeTetromino from the tetrominos array and add a new next block
        logger.debug("Tetromino position on grid finalised. Swap Next to Active, and create new Next");

        tetrominos.removeFirst();
        Tetromino active = getActiveTetromino();

        // Get the shape and position of the current Tetromino
        int[][] shape = active.getShape();
        int x = active.getX();
        int y = active.getY();

        // Check Next Tetromino can be added to gameGrid
        if (!checkCollision(x, y, shape)) {
            // Render the Current Next Tetromino on the grid and create a new Next Tetromino to show in Next Block Grid
            logger.debug("Next Tetromino fits on grid.");
            gameView.showTetromino(active);
            tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth()));
            reconfigureNextGrid();
        } else {
            // Next Tetromino can't be placed, trigger endGame.
            logger.debug("Collision detected when placing Tetromino on grid.");
            endGame();
        }
    }

    private void moveLeft() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX() - 1, active.getY(), active.getShape())) {
            active.moveLeft();
            updateActiveTetrominoOnGrid("left");
        } else {
            logger.debug("Collision detected when moving left, cannot move.");
        }
    }

    private void moveRight() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX() + 1, active.getY(), active.getShape())) {
            active.moveRight();
            updateActiveTetrominoOnGrid("right");
        } else {
            logger.debug("Collision detected when moving right, cannot move.");
        }
    }

    private void moveDown() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            // No collision - safe to move down
            active.moveDown();
            updateActiveTetrominoOnGrid("down");
        } else {
            // Collision detected - piece can't move down anymore, spawn new piece
            newActiveTetromino();
        }
    }

    private void rotate() {
        getActiveTetromino().rotateClockwise();
    }

    public void cLevel(double inter) {
        int cLevel = (int) ((120 - inter) / 10 + 1);
        gameView.setCurrentLevelLabel(String.valueOf(cLevel));
    }

    public void drop() {
        Tetromino active = getActiveTetromino();
        while (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            active.moveDown();
            updateActiveTetrominoOnGrid("down");
        }
        newActiveTetromino();
    }

    public int getCurrentScore() {
        return currentScore.getScore();
    }

    public Integer getLinesCleared() {
        return linesCleared;
    }

    public String getLinesClearedString() {
        return linesCleared.toString();
    }
}
