package org.pg33.ui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.pg33.model.GameGrid;
import org.pg33.model.NextBlockGrid;
import org.pg33.model.Settings;
import org.pg33.model.Tetromino;
import org.pg33.util.GameLoop;
import org.pg33.util.TetrominoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameController extends ConfigurationController {
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    // Settings are saved to the settings instance in settings controller and can be accessed using getters
    private final Settings settings = Settings.getInstance();
    @FXML
    public TextField enterNameField;
    private StageController stageController;
    //FXML access to scene components
    @FXML
    private Label scoreLabel;
    @FXML
    private Label currentLevel;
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
    private GameLoop gameLoop;
    private int score;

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
        // Initialise the tetrominos array for a new game and Spawn active block and next block
        tetrominos = new ArrayList<>();
        tetrominos.add(TetrominoFactory.createRandomTetromino()); // will be [0]
        tetrominos.add(TetrominoFactory.createRandomTetromino()); // will be [1]

        //Config game
        reconfigureGameGrid(); // Recreates the Game Grid and adds the active Tetromino to it
        reconfigureNextGrid(); // Recreates the next Block Grid and adds the next Tetromino to it

        gameLoop = new GameLoop(this);
        //TODO: Spawn preview block
        processTick();
    }

    public void showTetromino() {

        Tetromino tetromino = getActiveTetromino();
        // check if theres a grid and a tetromino if either is missing stop and log warning.
        if (tetromino == null || gameGrid == null) {
            logger.warn("Cannot display Tetromino: currentTetromino or gameGrid is null.");
            return;
        }

        // Get the shape and position of the current Tetromino
        int[][] shape = tetromino.getShape();
        int x = tetromino.getX();
        int y = tetromino.getY();

        // Render the Tetromino on the grid and add reference to the Pane in the Tetromino.shapePanes Arraylist
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
                    Pane block = tetromino.getBlock();
                    gameGrid.add(block, x + col, y + row);
                    tetromino.addShapePane(block);
                }
            }
        }
    }



    public void updateActiveTetrominoOnGrid(String direction) {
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
            case "rotate" -> {
                // not sure on this bit yet
//                // Get the shape and position of the current Tetromino
//                int[][] shape = tetromino.getShape();
//                int x = tetromino.getX();
//                int y = tetromino.getY();
//
//
//                int rows = shape.length;
//                int cols = shape[0].length;
//                int[][] rotated = new int[cols][rows];
//                for (int i = 0; i < rows; i++) {
//                    for (int j = 0; j < cols; j++) {
//                        rotated[j][rows - 1 - i] = shape[i][j];
//                    }
//                }
//
//                // Render the Tetromino on the grid with after rotating
//                for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
//                    for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
//                        if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
//                            Pane block = tetromino.getBlock();
//                            gameGrid.add(block, x + col, y + row);
//                            tetromino.addShapePane(block);
//                        }
//                    }
//                }
            }
        }
        gameGrid.requestFocus();
    }

    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
    }

    public void reconfigureGameGrid() {
        //Begin reconfigure game grid, remove old grid and add required number of rows/cols
        gameGridFrame.getChildren().clear();                // Clears existing gameGrid
        GameGrid newGrid = new GameGrid(settings.getFieldSize()); // Create new Game Grid as per the field size setting
        gameGrid = newGrid.getGrid();
        activeGrid = newGrid;

        gameGridFrame.getChildren().add(gameGrid); // Add new grid to screen inside the gridFrame StackPane
        showTetromino();
    }

    public void reconfigureNextGrid() {
        //Begin reconfigure game grid, remove old grid and add required number of rows/cols
        nextGridFrame.getChildren().clear();                // Clears existing nextGrid
        NextBlockGrid newGrid = new NextBlockGrid(getNextTetromino()); // Create new Next Block Grid of the same size as the next block. Centers block in next block frame
        nextGrid = newGrid.getGrid();

        nextGridFrame.getChildren().add(nextGrid); // Add new grid to screen inside the nextGridFrame StackPane
    }

    public void processTick() {
        gameLoop.start();
    }

    public boolean checkCollision(int x, int y, int[][] shape) {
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
        for (int row = activeGrid.getRows()-1; row >= 0; row--) {
            int filledCells = 0;
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow == row) {
                    filledCells ++;
                }
            }
            if (filledCells == activeGrid.getCols()) {
                return row;
            }
        }
        return -1;
    }

    private void clearRow(GridPane grid, int row) {
        List<Node> toRemove = new ArrayList<>();
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow == row){
                toRemove.add(node);
            }
        }
        grid.getChildren().removeAll(toRemove);
    }


    private void shiftRowsDown(GridPane grid, int clearedRow) {
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow < clearedRow) {
                GridPane.setRowIndex(node, nodeRow + 1);
            }
        }
    }

    public void clearFullRows(GridPane grid) {
        while(true) {
            int fullRow = findLowestFullRow(grid);
                    if (fullRow == -1) break;
                    clearRow(grid, fullRow);
            if (fullRow == -1) break;
            clearRow(grid, fullRow);
            shiftRowsDown(grid, fullRow);
        }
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
                case P -> {
                    if (gameLoop.getPaused()) {
                        resumeGame();
                    } else {
                        pauseGame();
                    }
                }
                case NUMPAD0 -> drop();
            }
        });
        gameGrid.requestFocus();
        setScreenVisibility("start", false);
    }

    public GridPane getGameGrid() {
        return gameGrid;
    }

    public void removeGameGridCell(int col, int row) {
        for (Node node : gameGrid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            Integer nodeCol = GridPane.getRowIndex(node);

            logger.debug("nodeRow: {}, nodeCol: {}", nodeRow, nodeCol);
            if (nodeRow != null && nodeRow == row && nodeCol != null && nodeCol == col) {
                logger.debug("node: {}", node);
                gameGrid.getChildren().remove(node);
            }
        }
    }

    public void removeGameGridCell(List<Integer> list) {
        gameGrid.getChildren().removeIf(node -> Objects.equals(GridPane.getColumnIndex(node), list.getFirst()) && Objects.equals(GridPane.getRowIndex(node), list.get(1)));
    }

    public void removeGameGridCell(Pane pane) {
        gameGrid.getChildren().remove(pane);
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

    private void setScreenVisibility(String screen, Boolean mode) {
        // fx:id of screen pane need to follow "{nameofscreenlowercase}Screen"
        // E.G. pauseScreen=pause, gameoverScreen=gameover, newhighscoreScreen=newhighscore
        String lookup = "#" + screen + "Screen";
        stageController.getScene().lookup(lookup).setVisible(mode);
    }


    public void quitToMainMenu(ActionEvent actionEvent) {
        // Unblur game screen and hide pause and game over screen
        logger.debug("Stage Controller change scene from Game to: MainMenu");
        blurGameScreen(false);
        setScreenVisibility("pause", false);
        setScreenVisibility("gameover", false);
        setScreenVisibility("start", true);
        enterNameField.setText(null);
        gameLoop.reset();
        gameLoop.stop();
        stageController.changeSceneTo("MainMenu");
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
        gameLoop.reset();
        gameLoop.stop();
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

    public void gameOver(ActionEvent actionEvent) {
        // show the game over menu and blur the game screen behind it
        // TODO: add New Highscore screen on game over screen that allows entering name and OK button to add it
        logger.debug("Game Over!");
        blurGameScreen(true);
        setScreenVisibility("gameover", true);
    }

    public void newActiveTetromino() {
        // Remove the current activeTetromino from the tetrominos array and add a new next block
        logger.debug("Clicked New Block Button");
        tetrominos.removeFirst();
        showTetromino();
        tetrominos.add(TetrominoFactory.createRandomTetromino());
        reconfigureNextGrid();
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
//        showTetromino();
    }

    public void score(long ticks, int rampRate, double inter){
        int clevel = (int) ((120 - inter) / 10 + 1);
        long points = (ticks * clevel) + rampRate / 100;
        score += points;
        System.out.println(score+ " " + ticks + " " + clevel + " " + rampRate);
        scoreLabel.setText(String.valueOf(score));
    }

    public void cLevel(double inter){
        int cLevel = (int) ((120 - inter) / 10 + 1);
        currentLevel.setText(String.valueOf(cLevel));
    }

    public void drop() {
        Tetromino active = getActiveTetromino();
        while (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            active.moveDown();
            updateActiveTetrominoOnGrid("down");
        }
        newActiveTetromino();
    }
}
