package org.pg33.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.pg33.model.SettingsModel;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.grid.NextBlockGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.model.tetromino.TetrominoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    //FXML access to scene components
    @FXML
    public TextField enterNameField;
    private StageController stageController;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label currentLevelLabel;
    @FXML
    private Label linesClearedLabel;
    @FXML
    private Label playerScoreLabel;
    @FXML
    private Label playerNameLabel;
    @FXML
    private StackPane gameGridFrame; // StackPane that contains the Main Game Grid
    @FXML
    private GridPane gameGrid; // Main Game Grid, the Active block can be manipulated here
    @FXML
    private StackPane nextGridFrame; // StackPane that contains the Main Game Grid
    @FXML
    private GridPane nextGrid; // Smaller Grid to display the Next Block

    //Member Variables / fields
    private ArrayList<Tetromino> tetrominos; // Currently created Tetromino pieces, [0] is active piece, [1] is next piece
    private TimeController timeController;
    private GameScoreModel currentScore;
    private Integer linesCleared; //
    private GameGrid activeGrid;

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

    //Member Functions
    public void initGame() {
        /*
         *  Sets up the initial game setting for every new game
         */

        // Initialise the tetrominos array and Spawn active block and next block
        tetrominos = new ArrayList<>();
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth())); // will be [0]
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth())); // will be [1]

        //Config game
        reconfigureGameGrid(); // Recreates the Game Grid and adds the active Tetromino to it
        reconfigureNextGrid(); // Recreates the next Block Grid and adds the next Tetromino to it

        // Reset Scores, Lines Cleared and Labels to 0
        currentScore = new GameScoreModel();
        linesCleared = 0;
        scoreLabel.setText(String.valueOf(0));
        linesClearedLabel.setText(String.valueOf(linesCleared));
        currentLevelLabel.setText(String.valueOf(settingsModel.getLevel()));

        // Reset gameLoop
        timeController = new TimeController(this);
        processTick();
    }

    public void showTetromino() {
        /*
         *  Adds the Active Tetromino to the gameGrid at the top line, about at the center
         */

        Tetromino active = getActiveTetromino();

        // Get the shape and position of the current Tetromino
        int[][] shape = active.getShape();
        int x = active.getX();
        int y = active.getY();

        // Render the Tetromino on the grid and add reference to the Pane in the Tetromino.shapePanes Arraylist
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
                    Pane block = active.getBlock();
                    gameGrid.add(block, x + col, y + row);
                    active.addShapePane(block);
                }
            }
        }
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
        gameGrid.requestFocus();
    }

    public void injectStageController(StageController stageController) {
        /*
         *  Adds the StageController Class instance to this class to easily access it, and other Controller Classes
         *
         */
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    public void reconfigureGameGrid() {
        /*
         *  Reconfigures the gameGrid
         *  Creates a new gameGrid with the required number of rows/cols
         *  Removes all children before recreating to not leave orphaned Panes
         */
        gameGridFrame.getChildren().clear();
        GameGrid newGrid = new GameGrid(settingsModel.getFieldWidth(), settingsModel.getFieldHeight()); // Create new Game Grid as per the field size settings
        gameGrid = newGrid.getGrid();
        activeGrid = newGrid;

        gameGridFrame.getChildren().add(gameGrid); // Add new grid to screen inside the gridFrame StackPane
        showTetromino();
    }

    public void reconfigureNextGrid() {
        /*
         *  Reconfigures the nextGrid
         *  Creates a new nextGrid with only the number of rows/cols as the Next Tetromino has
         *  Centers the Next Tetromino in the center of the nextGrid
         *  Removes all children before recreating to not leave orphaned Panes
         */

        nextGridFrame.getChildren().clear();
        NextBlockGrid newGrid = new NextBlockGrid(getNextTetromino()); // Create new Next Block Grid of the same size as the next Tetromino. Centers Tetromino in next block frame

        nextGridFrame.getChildren().add(newGrid.getGrid()); // Add new grid to screen inside the nextGridFrame StackPane
    }

    public void processTick() {
        timeController.start();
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
                    if (gridX < 0 || gridX >= gameGrid.getColumnCount() || gridY < 0 || gridY >= gameGrid.getRowCount()) { // checks if the calcualted values are outside the visable game area
                        clearFullRows(gameGrid);
                        return true; // Out of bounds
                    }
                    for (Node node : gameGrid.getChildren()) {              // Loop through all nodes in the game grid
                        Integer nodeRow = GridPane.getRowIndex(node);       // get the row of the existing blocks on the grid
                        Integer nodeCol = GridPane.getColumnIndex(node);

                        if (getActiveTetromino().getShapePanes().contains(node)) {
                            continue; // Skip this node - it's part of the current piece
                        }
                        if (nodeRow != null && nodeRow == gridY && nodeCol != null && nodeCol == gridX) { // checks if the calculated position collides with an existing block
                            clearFullRows(gameGrid);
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
        for (int row = activeGrid.getRows() - 1; row >= 0; row--) {
            int filledCells = 0;
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow == row) {
                    filledCells++;
                }
            }
            if (filledCells == activeGrid.getCols()) {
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
            scoreLabel.setText(String.valueOf(currentScore.getScore()));
            logger.debug("Score Updated: {}", getCurrentScore());
            linesCleared += rowsCleared;
            linesClearedLabel.setText(linesCleared.toString());
        }
    }


    public void startGame() {
        /*
         *  Starts the game timers and key events
         */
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
                    } else {
                        pauseGame();
                    }
                }
                case SPACE -> drop();
            }
        });
        gameGrid.requestFocus();
        setScreenVisibility("start", false);
        playerNameLabel.setText(enterNameField.getText());
    }

    public GridPane getGameGrid() {
        return gameGrid;
    }

    //Member FXML onAction Functions
    @FXML
    public void exitGame(ActionEvent actionEvent) {
        /*
         *  Confirms if user wants to exit the game, then exits, or dismisses the confirmation window
         */
        logger.debug("Exit Game?");
        stageController.exitConfirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                logger.debug("Exit Game: Yes");
                Platform.exit();
            }
        });
    }

    private void blurGameScreen(Boolean mode) {
        if (mode) {
            stageController.getScene().lookup("#gameScreen").setEffect(new BoxBlur());
            timeController.pause();
        } else {
            stageController.getScene().lookup("#gameScreen").setEffect(null);
            timeController.resume();
        }
    }

    private void setScreenVisibility(String screen, Boolean mode) {
        // fx:id of screen pane need to follow "{nameofscreenlowercase}Screen"
        // E.G. pauseScreen=pause, gameoverScreen=gameover, newhighscoreScreen=newhighscore
        String lookup = "#" + screen + "Screen";
        stageController.getScene().lookup(lookup).setVisible(mode);
    }

    public boolean quitToMainMenu() {
        /*
         *  Confirms if user wants to quit the game, then returns to the main menu, or dismisses the confirmation window
         */
        // Unblur game screen and hide pause and game over screen
        Optional<ButtonType> response = stageController.quitConfirmation.showAndWait();
        if (response.get() == ButtonType.YES) {
            logger.debug("Stage Controller change scene from Game to: MainMenu");
            blurGameScreen(false);
            setScreenVisibility("pause", false);
            setScreenVisibility("newHighscore", false);
            setScreenVisibility("gameover", false);
            setScreenVisibility("start", true);
            enterNameField.setText(null);
            timeController.reset();
            timeController.stop();
            stageController.changeSceneTo("MainMenu");
            return true;
        } else {
            return false;
        }
    }

    public void quitToMainMenu(ActionEvent actionEvent) {
        /*
         *  Triggered by Return to Main Menu button on Pause, New High Score and Game Over screens
         */
        quitToMainMenu();
    }


    public void resumeGame() {
        // Unblur Game screen and hide pause menu
        logger.debug("Resume Game.");
        blurGameScreen(false);
        setScreenVisibility("pause", false);
    }

    public void resumeGame(ActionEvent actionEvent) {
        resumeGame();
    }

    public void restartGame(ActionEvent actionEvent) {
        // Click button to start a new game of Tetris with the same settings as before
        logger.debug("Restart Game.");
        blurGameScreen(false);
        timeController.reset();
        timeController.stop();
        setScreenVisibility("newHighscore", false);
        setScreenVisibility("gameover", false);
        setScreenVisibility("start", true);
        initGame();
    }

    public void pauseGame() {
        // show the pause menu and blur the game screen behind it
        logger.debug("Game Paused");
        blurGameScreen(true);
        setScreenVisibility("pause", true);
    }

    public void pauseGame(ActionEvent actionEvent) {
        pauseGame();
    }

    public void gameOver() {
        // show the game over menu and blur the game screen behind it
        logger.debug("Game Over!");
        blurGameScreen(true);
        setScreenVisibility("gameover", true);
    }

    public void gameOver(ActionEvent actionEvent) {
        // Game over triggered by Temp Game Over Button
        gameOver();
    }

    /**
     * This Method adds the new High Score to the HighScores table and displays the New High Scores Screen
     */
    public void newHighScoreGameOver() {
        logger.debug("New High Score by {}!!! but also, Game Over.", playerNameLabel.getText());

        int position = highScoresModel.addHighScore(playerNameLabel.getText(), currentScore.getScore());
        stageController.highScoresView.updateHighScores(highScoresModel.getHighScores());

        String scoreText;
        switch (position) {
            case 1: {
                scoreText = position + "st: " + currentScore.getScore();
            }
            case 2: {
                scoreText = position + "nd: " + currentScore.getScore();
            }
            case 3: {
                scoreText = position + "rd: " + currentScore.getScore();
            }
            default: {
                scoreText = position + "th: " + currentScore.getScore();
            }
        }
        playerScoreLabel.setText(scoreText);
        blurGameScreen(true);
        setScreenVisibility("newHighscore", true);
        stageController.highScoresView.updateHighScores(highScoresModel.getHighScores());
    }

    /**
     * This Method check to see if the current game score is higher than any existing High Score.
     * <br></br>
     * If so, the score will be added and the New High Score Screen will be shown.<br>
     * If not, Game Over Screen will be shown.
     */
    public void endGame() {
        // TODO: Travel back in time and prevent Thanos from getting the Infinity Stones
        if (highScoresModel.checkHighScore(currentScore.getScore())) {
            newHighScoreGameOver();
        } else {
            gameOver();
        }
    }

    public void newActiveTetromino() {
        // Remove the current activeTetromino from the tetrominos array and add a new next block
        logger.debug("Tetromino position on grid finalised. Swap Next to Active and add new Next");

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
            showTetromino();
            tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth()));
            reconfigureNextGrid();
        } else {
            // Next Tetromino can't be placed, trigger endGame.
            logger.debug("Collision detected when placing Tetromino on grid.");
            endGame();
        }
    }

    public void newActiveTetromino(ActionEvent actionEvent) {
        newActiveTetromino();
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
        currentLevelLabel.setText(String.valueOf(cLevel));
    }

    public void drop() {
        Tetromino active = getActiveTetromino();
        while (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            active.moveDown();
            updateActiveTetrominoOnGrid("down");
        }
        newActiveTetromino();
    }

    public void quitButtonPressed(ActionEvent actionEvent) {
        // Quit button pressed in game while playing. Pause game and show quit confirmation, if no resume game.
        pauseGame();
        if (!quitToMainMenu()) {
            resumeGame();
        }
    }

    public int getCurrentScore() {
        return currentScore.getScore();
    }
}
