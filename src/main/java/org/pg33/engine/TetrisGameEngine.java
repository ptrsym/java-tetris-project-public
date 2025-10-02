package org.pg33.engine;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.Sound.SoundEffect;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.util.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Core game engine responsible for Tetris game logic including collision detection,
 * line clearing, tetromino management, and score calculation.
 */
public class TetrisGameEngine {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(TetrisGameEngine.class);

    //Variables: Local
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <p>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;


    //Variables: Object
    /**
     * Variable which holds the reference to the Player's Current Score, to allow updating the Player's score.
     */
    private final GameScoreModel currentScore;
    /**
     * Variable which holds the reference to the Player's GameGrid.
     */
    private GameGrid gameGrid;
    /**
     * Variable which holds the reference to the Player's GameState given as a Construction Parameter.
     */
    private final TetrisGameState gameState;
    /**
     * Variable which holds the reference to the PlayerController given as a Construction Parameter.
     */
    private final PlayerController playerController;

    //Constructors
    /**
     * Creates a TetrisGame Engine and adds the given GameState.
     * @param playerController The PlayerController for the Player.
     * @param gameState The GameState for the Players current Game.
     */
    public TetrisGameEngine(PlayerController playerController, TetrisGameState gameState) {
        this.gameState = gameState.getGameState();
        this.playerController = playerController;
        this.playerLogger = LoggerFactory.getLogger("GameEngine: " + gameState.getPlayerNo());
        this.currentScore = Objects.requireNonNull(this.gameState).getGameScore();

        playerLogger.debug("New GameEngine Created: {}", this);
    }

    //Methods
    //Methods: Setters
    /**
     * Set the game grid for collision detection and row clearing
     * @param gameGrid The GameGrid to use in the Players current Game
     */
    public void setGameGrid(GameGrid gameGrid) {
        playerLogger.trace("Setting the GameGrid: {}", gameGrid);
        this.gameGrid = gameGrid;
    }


    //Methods: Getters
    /**
     * Returns this GameEngine
     * @return This {@code GameEngine}
     */
    public TetrisGameEngine getEngine() {
        playerLogger.trace("Getting the GameEngine.");
        return this;
    }


    //Methods: Logic - Tetromino
//    /**
//     * Check if the given position and shape would collide with existing blocks or boundaries
//     * @param x The {@code x} value of the Tetromino which corresponds to the Column on the grid
//     * @param y The {@code y} value of the Tetromino which corresponds to the Row on the grid
//     * @param shape The {@code shape} value of the Tetromino which defines the block locations of the Tetromino's Shape
//     * @return
//     *     {@code true} if Tetromino has no Collision
//     *     {@code false} if Tetromino Collides when trying to move
//     */
//    public boolean checkCollision(int x, int y, int[][] shape) {
//        playerLogger.trace("Checking if the Active Tetromino collides with any other Tetromino's or boundaries.");
//        for (int row = 0; row < shape.length; row++) {
//            for (int col = 0; col < shape[row].length; col++) {
//                if (shape[row][col] != 0) {
//                    int gridX = x + col;
//                    int gridY = y + row;
//
//                    // Check boundaries
//                    if (gridX < 0 || gridX >= gameGrid.getGrid().getColumnCount() ||
//                        gridY < 0 || gridY >= gameGrid.getGrid().getRowCount()) {
//                        playerLogger.trace("Out of bounds Collision.");
//                        return true; // Out of bounds collision
//                    }
//
//                    // Check collision with existing blocks
//                    for (Node node : gameGrid.getGrid().getChildren()) {
//                        Integer nodeRow = GridPane.getRowIndex(node);
//                        Integer nodeCol = GridPane.getColumnIndex(node);
//
//                        // Skip nodes that are part of the current active piece
//                        if (gameState.getActiveTetromino().getShapePanes().contains(node)) {
//                            playerLogger.trace("Skip node as it is part of the Active Tetromino");
//                            continue;
//                        }
//
//                        if (nodeRow != null && nodeRow == gridY &&
//                            nodeCol != null && nodeCol == gridX) {
//                            playerLogger.debug("Collision with existing block");
//                            return true; // Collision with existing block
//                        }
//                    }
//                }
//            }
//        }
//        playerLogger.trace("No Collision detected.");
//        return false;
//    }

    /**
     * Check if the given position and shape would collide with existing blocks or boundaries
     * @param x The {@code x} value of the Tetromino which corresponds to the Column on the grid
     * @param y The {@code y} value of the Tetromino which corresponds to the Row on the grid
     * @param blockShape The {@code shape} value of the Tetromino which defines the block locations of the Tetromino's Shape
     * @return
     *     {@code true} if Tetromino has no Collision
     *     {@code false} if Tetromino Collides when trying to move
     */
    public boolean checkCollision(int x, int y, Pane[][] blockShape) {
        playerLogger.trace("Checking if the Active Tetromino collides with any other Tetromino's or boundaries.");

        // get list of nodes in the gameGrid Except for the Nodes in the Active Tetromino
        ArrayList<Node> gameGridNodes = new ArrayList<>();
        for (Node node : gameGrid.getGrid().getChildren()) {
            if (!gameState.getActiveTetromino().getShapePanes().contains(node)) {
                gameGridNodes.add(node);
            }
        }

        for (int row = 0; row < blockShape.length; row++) {
            for (int col = 0; col < blockShape[row].length; col++) {
                if (blockShape[row][col] != null) {
                    int gridX = x + col;
                    int gridY = y + row;

                    // Check boundaries
                    if (gridX < 0 || gridX >= gameGrid.getGrid().getColumnCount() ||
                            gridY < 0 || gridY >= gameGrid.getGrid().getRowCount()) {
                        playerLogger.trace("Out of bounds Collision.");
                        return true; // Out of bounds collision
                    }

                    // Check collision with existing blocks
                    for (Node node : gameGridNodes) {
                        Integer nodeRow = GridPane.getRowIndex(node);
                        Integer nodeCol = GridPane.getColumnIndex(node);

                        if (nodeRow != null && nodeRow == gridY &&
                                nodeCol != null && nodeCol == gridX) {
                            playerLogger.debug("Collision with existing block");
                            return true; // Collision with existing block
                        }
                    }
                }
            }
        }
        playerLogger.trace("No Collision detected.");
        return false;
    }
    
    /**
     * Attempt to move the active tetromino left
     * @return
     *     {@code true} if Tetromino has no Collision, and move left
     *     {@code false} if Tetromino Collides when trying to move left
     */
    public boolean moveLeft() {
        Tetromino active = gameState.getActiveTetromino();
        if (!checkCollision(active.getX() - 1, active.getY(), active.getShape())) {
            playerLogger.debug("No Collision detected, moving left.");
            active.moveLeft();
            return true;
        }
        playerLogger.debug("Collision detected when moving left, cannot move.");
        return false;
    }
    
    /**
     * Attempt to move the active tetromino right
     * @return
     *     {@code true} if Tetromino has no Collision, and move left
     *     {@code false} if Tetromino Collides when trying to move left     */
    public boolean moveRight() {
        Tetromino active = gameState.getActiveTetromino();
        if (!checkCollision(active.getX() + 1, active.getY(), active.getShape())) {
            playerLogger.debug("No Collision detected, moving right.");
            active.moveRight();
            return true;
        }
        playerLogger.debug("Collision detected when moving right, cannot move.");
        return false;
    }
    
    /**
     * Attempt to move the active tetromino down
     * @return
     *     {@code true} if Tetromino has no Collision, and move down
     *     {@code false} if Tetromino Collides when trying to move down (piece should be locked in position)
     */
    public boolean moveDown() {
        Tetromino active = gameState.getActiveTetromino();
        if (!checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            playerLogger.debug("No Collision detected, moving down.");
            active.moveDown();
            return true;
        }
        playerLogger.debug("Collision detected when moving down, piece should be locked.");
        return false;
    }
    
    /**
     * Rotate the active tetromino clockwise
     */
    public void rotate() {
        playerLogger.debug("Rotating Tetromino.");
        Tetromino active = gameState.getActiveTetromino();
        if (!checkCollision(active.getX(), active.getY(), active.getNextRotation())) {
            gameState.getActiveTetromino().rotateClockwise();
            logger.debug("Rotated Tetromino.");
        } else {
            logger.debug("Rotating Collision: Can't rotate Tetromino.");
        }
    }

    /**
     * Cycle to the next tetromino and check if game should end.
     * <p>
     * Removes the First Index ([0] Active Tetromino) from the Array. This causes the Second Index ([1] Next Tetromino)
     * to move to Index [0] becoming the Active Tetromino.
     * @return
     *     {@code true} if new Tetromino can be placed on the GameGrid
     *     {@code false} if new Tetromino Collides when trying to add to the GameGrid, GameOver
     */
    public boolean spawnNextTetromino() {
        playerLogger.debug("Tetromino position finalized. Swapping next to active and creating new next piece.");
        
//        //Removes the First Index ([0] Active Tetromino) from the Array. This causes the Second Index ([1] Next Tetromino) to move to Index [0]
//        gameState.removeActiveTetromino();
        
        //Gets the New Active Tetromino
        Tetromino active = gameState.getActiveTetromino();
        int x = active.getX();
        int y = active.getY();
        
        // Check if next tetromino can be placed - don't exclude any pieces since we're checking spawn position
        if (!checkCollisionForSpawn(x, y, active.getShape())) {
            playerLogger.debug("No Collision detected Next Tetromino can be placed on the GameGrid.");
            return true;
        } else {
            playerLogger.debug("Collision detected when placing new tetromino - game over.");
            return false;
        }
    }

    /**
     * Check collision for spawning a new piece (excludes the new piece's own panes)
     */
    private boolean checkCollisionForSpawn(int x, int y, Pane[][] blockShape) {
        playerLogger.trace("Checking if new Tetromino can spawn without collision.");

        for (int row = 0; row < blockShape.length; row++) {
            for (int col = 0; col < blockShape[row].length; col++) {
                if (blockShape[row][col] != null) {
                    int gridX = x + col;
                    int gridY = y + row;

                    // Check boundaries
                    if (gridX < 0 || gridX >= gameGrid.getGrid().getColumnCount() ||
                            gridY < 0 || gridY >= gameGrid.getGrid().getRowCount()) {
                        playerLogger.trace("Out of bounds Collision.");
                        return true; // Out of bounds collision
                    }

                    // Check collision with ANY existing blocks on the grid
                    for (Node node : gameGrid.getGrid().getChildren()) {
                        Integer nodeRow = GridPane.getRowIndex(node);
                        Integer nodeCol = GridPane.getColumnIndex(node);

                        // Skip if this node is part of the new piece we're checking
                        if (node == blockShape[row][col]) {
                            continue;
                        }

                        if (nodeRow != null && nodeRow == gridY &&
                                nodeCol != null && nodeCol == gridX) {
                            playerLogger.debug("Collision with existing block at spawn position");
                            return true; // Collision with existing block
                        }
                    }
                }
            }
        }
        playerLogger.trace("No Collision detected at spawn position.");
        return false;
    }


    //Methods: Logic - Rows
    /**
     * Find the lowest full row in the grid
     */
    private int findLowestFullRow(GridPane grid) {
        playerLogger.trace("Finding the lowest full row in GameGrid.");
        for (int row = gameGrid.getRows() - 1; row >= 0; row--) {
            int filledCells = 0;
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow == row) {
//                    playerLogger.trace("Cell is Full: {},{}", nodeRow, GridPane.getColumnIndex(node));
                    filledCells++;
                }
            }
            if (filledCells == gameGrid.getCols()) {
//                playerLogger.trace("Row is Full: {}", row);
                return row;
            }
        }
//        playerLogger.trace("No full rows found.");
        return -1;
    }

    /**
     * Find all full rows in the given GridPane and return them as a sorted list.
     * This replaces the old findLowestFullRow() approach and collects *all* full rows at once.
     */
    private List<Integer> findFullRows(GridPane grid) {
        List<Integer> fullRows = new ArrayList<>();

        // Scan from bottom row (highest index) up to top row (index 0)
        for (int row = gameGrid.getRows() - 1; row >= 0; row--) {
            int filledCells = 0;

            // Count how many blocks exist in this row
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow == row) {
                    filledCells++;
                }
            }

            if (filledCells == gameGrid.getCols()) {
                // Row is completely filled → mark it for clearing
                fullRows.add(row);
            }
        }

        // Sort ascending so we clear top-most rows first
        Collections.sort(fullRows);
        return fullRows;
    }

    /**
     * Animate clearing all the given rows at once, then actually remove their nodes.
     */

    public boolean isAnimating = false;

    private void animateAndClearRows(GridPane grid, List<Integer> fullRows, Runnable onComplete) {
        List<Node> toRemove = new ArrayList<>();

        // Collect all nodes in the rows that are full
        for (Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeRow != null && fullRows.contains(nodeRow)) {
                toRemove.add(node);
            }
        }

        if (toRemove.isEmpty()) {
            onComplete.run();
            return;
        }

        List<Animation> transitions = new ArrayList<>();

        for (Node block : toRemove) {
            // --- SCALE TRANSITION (shrink to 0) ---
            ScaleTransition st = new ScaleTransition(Duration.millis(200), block);
            st.setFromX(1.0);
            st.setFromY(1.0);
            st.setToX(0.0);
            st.setToY(0.0);
            st.setInterpolator(Interpolator.EASE_IN);

            // --- FADE TRANSITION (fade to invisible) ---
            FadeTransition ft = new FadeTransition(Duration.millis(200), block);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setInterpolator(Interpolator.EASE_IN);

            // Combine scale + fade so they happen at the same time
            ParallelTransition combo = new ParallelTransition(st, ft);
            transitions.add(combo);
        }

        // Play all block animations together
        ParallelTransition pt = new ParallelTransition();
        pt.getChildren().addAll(transitions);

        pt.setOnFinished(event -> {
            // Remove blocks from grid after animation completes
            grid.getChildren().removeAll(toRemove);
            onComplete.run();
        });

        pt.play();
    }


    /**
     * Shift all rows above the *highest cleared row* downward by one for each cleared row.
     */
    private void shiftRowsDown(GridPane grid, List<Integer> clearedRows) {
        // process rows in ascending order to avoid messing up indices as it shifts
        for (Integer clearedRow : clearedRows) {
            for (Node node : grid.getChildren()) {
                Integer nodeRow = GridPane.getRowIndex(node);
                if (nodeRow != null && nodeRow < clearedRow) {
                    GridPane.setRowIndex(node, nodeRow + 1); // shift down one
                }
            }
        }
    }

    /**
     * Update score and level based on the number of cleared rows.
     */
    private void updateScoreAndLevel(int rowsCleared) {
        int oldScore = currentScore.getScore();
        int addScore = 0;

        // Standard Tetris scoring (customizable)
        switch (rowsCleared) {
            case 1 -> addScore = 100;
            case 2 -> addScore = 150;
            case 3 -> addScore = 200;
            case 4 -> addScore = 250;
        }

        currentScore.processScore(addScore, rowsCleared);
        gameState.addLinesCleared(rowsCleared);
        calcLevel();

        playerLogger.debug("Rows cleared: {}; adding: {} to score.", rowsCleared, addScore);
        playerLogger.debug("Score updated from: {} to: {}", oldScore, currentScore.getScore());
    }

    /**
     * Main method to find, animate, clear, shift, and score full rows.
     */
    public boolean clearFullRows(GridPane grid, Runnable onAnimationComplete) {
        List<Integer> fullRows = findFullRows(grid);

        if (fullRows.isEmpty()) {
            playerLogger.trace("No full rows found.");
            // nothing to animate run continuation immediately if provided
            if (onAnimationComplete != null) {
                onAnimationComplete.run();

            }
            return false;
        }

        switch (fullRows.size()) {
            case 1 -> {
                if (gameState.getLinesCleared() == 0) {
                    SoundEffect.EffectSound.FIRST_LINE_CLEARED.play();
                } else {
                    SoundEffect.EffectSound.ONE_LINE_CLEARED.play();
                }
            }
            case 2 -> {
                SoundEffect.EffectSound.TWO_LINES_CLEARED.play();
            }
            case 3 -> {
                SoundEffect.EffectSound.THREE_LINES_CLEARED.play();
            }
            case 4 -> {
                SoundEffect.EffectSound.FOUR_LINES_CLEARED.play();
            }
        }

        playerLogger.trace("Clearing full rows: {}", fullRows);

        // Animate → then remove → then shift → then update score/level → then run provided onAnimationComplete
        isAnimating = true;
        animateAndClearRows(grid, fullRows, () -> {
            shiftRowsDown(grid, fullRows);
            updateScoreAndLevel(fullRows.size());
            isAnimating = false;
            if (onAnimationComplete != null) {
                onAnimationComplete.run();
            }
        });
        return true;
    }

    // Overload for backward-compatibility (no continuation)
    public boolean clearFullRows(GridPane grid) {
        return clearFullRows(grid, null);
    }

    private void calcLevel() {
        int startLevel = gameState.getStartLevel();
        int currentLevel = gameState.getCurrentLevel();
        int linesCleared = gameState.getLinesCleared();
        int newLevel = startLevel + Math.floorDiv(linesCleared, 10);
        if (newLevel > currentLevel) {
            gameState.setCurrentLevel(newLevel);
            playerController.updateLevelLabel(gameState.getCurrentLevelString());
            playerController.updateTimeControllerInterval(newLevel);
        }
    }

}