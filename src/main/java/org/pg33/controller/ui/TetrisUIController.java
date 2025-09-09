package org.pg33.controller.ui;

import org.pg33.model.game.TetrisGameState;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.GameView;
import org.pg33.view.HighScoresView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller responsible for managing UI updates and interactions.
 * Handles updating game labels, managing screen visibility, and coordinating with GameView.
 */
public class TetrisUIController {
    private static final Logger logger = LoggerFactory.getLogger(TetrisUIController.class);
    
    private GameView gameView;
    private HighScoresView highScoresView;
    private final HighScoresModel highScoresModel = HighScoresModel.getInstance();
    
    public TetrisUIController(GameView gameView, HighScoresView highScoresView) {
        this.gameView = gameView;
        this.highScoresView = highScoresView;
    }
    
    /**
     * Initialize the game UI for a new game
     */
    public void initializeGameUI(TetrisGameState gameState) {
        gameView.initGame();
        updateAllLabels(gameState);
    }
    
    /**
     * Update all game labels with current state
     */
    public void updateAllLabels(TetrisGameState gameState) {
        updateScoreLabel(gameState.getScoreValue());
        updateLinesClearedLabel(gameState.getLinesClearedString());
        updatePlayerNameLabel(gameState.getPlayerName());
    }
    
    /**
     * Update the current score label
     */
    public void updateScoreLabel(int score) {
        gameView.setCurrentScoreLabel(String.valueOf(score));
    }
    
    /**
     * Update the lines cleared label
     */
    public void updateLinesClearedLabel(String linesCleared) {
        gameView.setLinesClearedLabel(linesCleared);
    }
    
    /**
     * Update the current level label
     */
    public void updateLevelLabel(String level) {
        gameView.setCurrentLevelLabel(level);
    }
    
    /**
     * Update the player name label
     */
    public void updatePlayerNameLabel(String playerName) {
        gameView.setPlayerNameLabel(playerName);
    }
    
    /**
     * Configure the game grid for a new game
     */
    public void configureGameGrid(int cols, int rows, Tetromino activeTetromino) {
        gameView.reconfigureGameGrid(cols, rows, activeTetromino);
    }
    
    /**
     * Configure the next block grid
     */
    public void configureNextGrid(Tetromino nextTetromino) {
        gameView.reconfigureNextGrid(nextTetromino);
    }
    
    /**
     * Update the visual position of the active tetromino
     */
    public void updateTetrominoPosition(String direction) {
        // Delegate to game view - this could be enhanced to be more generic
        // For now, maintaining compatibility with existing GameView method
        if (gameView instanceof org.pg33.view.GameView) {
            // We need to access the updateActiveTetrominoOnGrid method
            // This might need to be refactored further to make it more generic
        }
    }
    
    /**
     * Show a tetromino on the game grid
     */
    public void showTetromino(Tetromino tetromino) {
        gameView.showTetromino(tetromino);
    }
    
    /**
     * Set focus on the game grid
     */
    public void setGameGridFocus() {
        gameView.getFocusGameGrid();
    }
    
    /**
     * Handle pause game UI changes
     */
    public void pauseGame() {
        gameView.pauseGame();
    }
    
    /**
     * Handle resume game UI changes
     */
    public void resumeGame() {
        gameView.resumeGame();
    }
    
    /**
     * Handle game over scenario
     */
    public void handleGameOver(TetrisGameState gameState, boolean isNewHighScore) {
        if (isNewHighScore) {
            handleNewHighScore(gameState);
        }
        gameView.gameOver(isNewHighScore);
    }
    
    /**
     * Handle new high score scenario
     */
    private void handleNewHighScore(TetrisGameState gameState) {
        String playerName = gameState.getPlayerName();
        int score = gameState.getScoreValue();
        
        logger.debug("New High Score by {}!!! Score: {}", playerName, score);
        
        int position = highScoresModel.addHighScore(playerName, score);
        highScoresView.updateHighScores(highScoresModel.getHighScores());
        
        String scoreText = formatScorePosition(position, score);
        gameView.setPlayerScoreLabel(scoreText);
    }
    
    /**
     * Format the score position text (1st, 2nd, 3rd, etc.)
     */
    private String formatScorePosition(int position, int score) {
        String suffix = switch (position) {
            case 1 -> "st";
            case 2 -> "nd";
            case 3 -> "rd";
            default -> "th";
        };
        return position + suffix + ": " + score;
    }
    
    /**
     * Check if current score qualifies as a high score
     */
    public boolean isNewHighScore(int score) {
        return highScoresModel.checkHighScore(score);
    }
    
    /**
     * Get the player name from the UI
     */
    public String getPlayerName() {
        return gameView.getPlayerNameLabel();
    }
    
    // Getters for injected dependencies
    public GameView getGameView() {
        return gameView;
    }
    
    public HighScoresView getHighScoresView() {
        return highScoresView;
    }
}