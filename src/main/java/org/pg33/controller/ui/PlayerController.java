package org.pg33.controller.ui;

import org.pg33.controller.StageController;
import org.pg33.controller.TimeController;
import org.pg33.engine.TetrisGameEngine;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.PlayerView;
import org.pg33.view.HighScoresView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller responsible for managing UI updates and interactions.
 * Handles updating game labels, managing screen visibility, and coordinating with PlayerView.
 */
public class PlayerController {
    private static final Logger logger = LoggerFactory.getLogger(PlayerController.class);
    
    private PlayerView playerView;
    private TetrisGameState gameState;
    private TetrisGameEngine gameEngine;
    private HighScoresView highScoresView;
    private TimeController timeController;
    private final HighScoresModel highScoresModel = HighScoresModel.getInstance();
    
    public PlayerController(StageController stageController, int player) {
        this.gameState = new TetrisGameState();
        this.gameEngine = new TetrisGameEngine();
//        this.timeController = new TimeController(this);
        if (player == 1) {
            this.playerView = stageController.player1View.getGameView();
        } else if (player == 2) {
            this.playerView = stageController.player2View.getGameView();
        }
        this.playerView = stageController.player1View.getGameView();
        this.highScoresView = stageController.highScoresView.getHighScoresView();
    }
    
    /**
     * Initialize the game UI for a new game
     */
    public void initializeGameUI(Tetromino tetromino) {
        playerView.initGame();
        updateAllLabels();
        playerView.showTetromino(tetromino);
        gameState.setGameGrid(playerView.getGameGrid());
        gameEngine.setGameGrid(playerView.getGameGrid());
        configureNextGrid();
    }

    /**
     * Update all game labels with current state
     */
    public void updateAllLabels() {
        updateScoreLabel(gameState.getScoreValue());
        updateLinesClearedLabel(gameState.getLinesClearedString());
        updatePlayerNameLabel(gameState.getPlayerName());
        updatePlayerTypeLabel(gameState.getPlayerType());
    }
    
    /**
     * Update the current score label
     */
    public void updateScoreLabel(int score) {
        playerView.setCurrentScoreLabel(String.valueOf(score));
    }
    
    /**
     * Update the lines cleared label
     */
    public void updateLinesClearedLabel(String linesCleared) {
        playerView.setLinesClearedLabel(linesCleared);
    }
    
    /**
     * Update the current level label
     */
    public void updateLevelLabel(String level) {
        playerView.setCurrentLevelLabel(level);
    }
    
    /**
     * Update the player name labels
     */
    public void updatePlayerNameLabel(String playerName) {
        playerView.setPlayerNameLabel(playerName);
        playerView.setCurrentPlayerNameLabel(playerName);
    }

    /**
     * Update the player type label
     */
    public void updatePlayerTypeLabel(String type) {
        playerView.setCurrentPlayerTypeLabel(type);
    }

    /**
     * Configure the game grid for a new game
     */
    public void configureGameGrid(int cols, int rows, Tetromino activeTetromino) {
        playerView.reconfigureGameGrid(cols, rows, activeTetromino);
    }
    
    /**
     * Configure the next block grid
     */
    public void configureNextGrid() {
        playerView.reconfigureNextGrid(gameEngine.getNextTetromino());
    }
    
    /**
     * Update the visual position of the active tetromino
     */
    public void updateTetrominoPosition(String direction) {
        // Delegate to game view - this could be enhanced to be more generic
        // For now, maintaining compatibility with existing PlayerView method
        if (playerView instanceof PlayerView) {
            // We need to access the updateActiveTetrominoOnGrid method
            // This might need to be refactored further to make it more generic
        }
    }
    
    /**
     * Show a tetromino on the game grid
     */
    public void showTetromino(Tetromino tetromino) {
        playerView.showTetromino(tetromino);
    }
    
    /**
     * Set focus on the game grid
     */
    public void setGameGridFocus() {
        playerView.getFocusGameGrid();
    }
    
    /**
     * Handle pause game UI changes
     */
    public void pauseGame() {
        playerView.pauseGame();
    }
    
    /**
     * Handle resume game UI changes
     */
    public void resumeGame() {
        playerView.resumeGame();
    }
    
    /**
     * Handle game over scenario
     */
    public void handleGameOver(TetrisGameState gameState, boolean isNewHighScore) {
        if (isNewHighScore) {
            handleNewHighScore(gameState);
        }
        playerView.gameOver(isNewHighScore);
    }
    
    /**
     * Handle new high score scenario
     */
    private void handleNewHighScore(TetrisGameState gameState) {
        String playerName = gameState.getPlayerName();
        String type = gameState.getPlayerType();
        int score = gameState.getScoreValue();

        logger.debug("New High Score by {}!!! Score: {}", playerName, score);

        int position = highScoresModel.addHighScore(playerName, score, type);
        //TODO: Move updating the HighScores out of PlayerController
        highScoresView.updateHighScores(highScoresModel.getHighScores());
        
        String scoreText = formatScorePosition(position, score);
        playerView.setPlayerScoreLabel(scoreText);
        playerView.setCurrentPlayerTypeLabel(type);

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
        return playerView.getPlayerNameLabel();
    }
    
    // Getters for injected dependencies
    public PlayerView getGameView() {
        return playerView;
    }

    public PlayerView getPlayerView() {
        return playerView;
    }

    public TetrisGameState getGameState() {
        return gameState;
    }

    public TetrisGameEngine getGameEngine() {
        return gameEngine;
    }
}