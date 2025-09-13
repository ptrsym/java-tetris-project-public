package org.pg33.engine;

import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import org.pg33.model.SettingsModel;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.model.tetromino.TetrominoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Core game engine responsible for Tetris game logic including collision detection,
 * line clearing, tetromino management, and score calculation.
 */
public class TetrisGameEngine {
    private static final Logger logger = LoggerFactory.getLogger(TetrisGameEngine.class);
    
    private final SettingsModel settingsModel = SettingsModel.getInstance();
    
    private ArrayList<Tetromino> tetrominos;
    private GameScoreModel currentScore;
    private Integer linesCleared;
    private GameGrid gameGrid;
    
    public TetrisGameEngine() {
        initializeGame();
    }
    
    /**
     * Initialize or reset the game engine for a new game
     */
    public void initializeGame() {
        currentScore = new GameScoreModel();
        linesCleared = 0;
        
        // Initialize tetrominos array with active and next pieces
        tetrominos = new ArrayList<>();
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth()));
        tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth()));
    }
    
    /**
     * Set the game grid for collision detection and row clearing
     */
    public void setGameGrid(GameGrid gameGrid) {
        this.gameGrid = gameGrid;
    }

    public TetrisGameEngine getEngine() {
        return this;
    }
    /**
     * Get the currently active tetromino
     */
    public Tetromino getActiveTetromino() {
        return tetrominos.getFirst();
    }
    
    /**
     * Get the next tetromino to be displayed
     */
    public Tetromino getNextTetromino() {
        return tetrominos.get(1);
    }
    
    /**
     * Check if the given position and shape would collide with existing blocks or boundaries
     */
    public boolean checkCollision(int x, int y, int[][] shape) {
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] != 0) {
                    int gridX = x + col;
                    int gridY = y + row;
                    
                    // Check boundaries
                    if (gridX < 0 || gridX >= gameGrid.getGrid().getColumnCount() || 
                        gridY < 0 || gridY >= gameGrid.getGrid().getRowCount()) {
                        return true; // Out of bounds collision
                    }
                    
                    // Check collision with existing blocks
                    for (Node node : gameGrid.getGrid().getChildren()) {
                        Integer nodeRow = GridPane.getRowIndex(node);
                        Integer nodeCol = GridPane.getColumnIndex(node);
                        
                        // Skip nodes that are part of the current active piece
                        if (getActiveTetromino().getShapePanes().contains(node)) {
                            continue;
                        }
                        
                        if (nodeRow != null && nodeRow == gridY && 
                            nodeCol != null && nodeCol == gridX) {
                            return true; // Collision with existing block
                        }
                    }
                }
            }
        }
        return false; // No collision
    }
    
    /**
     * Attempt to move the active tetromino left
     */
    public boolean moveLeft() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX() - 1, active.getY(), active.getShape())) {
            active.moveLeft();
            return true;
        }
        logger.debug("Collision detected when moving left, cannot move.");
        return false;
    }
    
    /**
     * Attempt to move the active tetromino right
     */
    public boolean moveRight() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX() + 1, active.getY(), active.getShape())) {
            active.moveRight();
            return true;
        }
        logger.debug("Collision detected when moving right, cannot move.");
        return false;
    }
    
    /**
     * Attempt to move the active tetromino down
     * @return true if moved successfully, false if collision detected (piece should be locked)
     */
    public boolean moveDown() {
        Tetromino active = getActiveTetromino();
        if (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            active.moveDown();
            return true;
        }
        return false; // Collision - piece should be locked
    }
    
    /**
     * Rotate the active tetromino clockwise
     */
    public void rotate() {
        getActiveTetromino().rotateClockwise();
    }
    
    /**
     * Drop the active tetromino as far as possible
     */
    public void drop() {
        Tetromino active = getActiveTetromino();
        while (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            active.moveDown();
        }
    }
    
    /**
     * Cycle to the next tetromino and check if game should end
     * @return true if new piece can be placed, false if game over
     */
    public boolean spawnNextTetromino() {
        logger.debug("Tetromino position finalized. Swapping next to active and creating new next piece.");
        
        tetrominos.removeFirst();
        Tetromino active = getActiveTetromino();
        
        int[][] shape = active.getShape();
        int x = active.getX();
        int y = active.getY();
        
        // Check if next tetromino can be placed
        if (!checkCollision(x, y, shape)) {
            tetrominos.add(TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth()));
            return true;
        } else {
            logger.debug("Collision detected when placing new tetromino - game over.");
            return false;
        }
    }
    
    /**
     * Find the lowest full row in the grid
     */
    private int findLowestFullRow(GridPane grid) {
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
        return -1; // No full row found
    }
    
    /**
     * Clear a specific row from the grid
     */
    private void clearRow(GridPane grid, int row) {
        List<Node> toRemove = new ArrayList<>();
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow == row) {
                toRemove.add(node);
            }
        }
        grid.getChildren().removeAll(toRemove);
    }
    
    /**
     * Shift all rows above the cleared row down by one
     */
    private void shiftRowsDown(GridPane grid, int clearedRow) {
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && nodeRow < clearedRow) {
                GridPane.setRowIndex(node, nodeRow + 1);
            }
        }
    }
    
    /**
     * Clear all full rows and update score
     * @return number of rows cleared
     */
    public int clearFullRows(GridPane grid) {
        int rowsCleared = 0;
        while (true) {
            int fullRow = findLowestFullRow(grid);
            if (fullRow == -1) break;
            
            rowsCleared++;
            clearRow(grid, fullRow);
            shiftRowsDown(grid, fullRow);
        }
        
        if (rowsCleared > 0) {
            if (rowsCleared == 1) {
                logger.debug("Rows cleared: {}", rowsCleared);
                currentScore.processScore(100, rowsCleared);
                linesCleared += rowsCleared;
                logger.debug("Score updated: {}", currentScore.getScore());
            }
            if (rowsCleared == 2) {
                logger.debug("Rows cleared: {}", rowsCleared);
                currentScore.processScore(150, rowsCleared);
                linesCleared += rowsCleared;
                logger.debug("Score updated: {}", currentScore.getScore());
            }
            if (rowsCleared == 3) {
                logger.debug("Rows cleared: {}", rowsCleared);
                currentScore.processScore(200, rowsCleared);
                linesCleared += rowsCleared;
                logger.debug("Score updated: {}", currentScore.getScore());
            }
            if (rowsCleared == 4) {
                logger.debug("Rows cleared: {}", rowsCleared);
                currentScore.processScore(250, rowsCleared);
                linesCleared += rowsCleared;
                logger.debug("Score updated: {}", currentScore.getScore());
            }
        }
        
        return rowsCleared;
    }
    
    // Getters for game state
    public int getCurrentScore() {
        return currentScore.getScore();
    }
    
    public Integer getLinesCleared() {
        return linesCleared;
    }
    
    public String getLinesClearedString() {
        return linesCleared.toString();
    }
    
    public GameScoreModel getGameScoreModel() {
        return currentScore;
    }
}