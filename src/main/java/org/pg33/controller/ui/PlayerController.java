package org.pg33.controller.ui;

import org.pg33.controller.GameController;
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
 * Controller responsible for controlling and co-ordinating the players game.
 * <p>
 * Co-ordinates between the PlayerView, TetrisGameEngine, TimeController, TetrisGameState.
 */
public class PlayerController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private PlayerView playerView;
    private final TetrisGameState gameState;
    private final TetrisGameEngine gameEngine;
    private HighScoresView highScoresView;
    private final TimeController timeController;
    private final GameController gameController;
    private final StageController stageController;
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <br><br>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;
    private final HighScoresModel highScoresModel = HighScoresModel.getInstance();
    
    public PlayerController(GameController gameController, StageController stageController, int playerNo, String playerType) {
        logger.debug("Creating Player {} PlayerController.", playerNo);
        this.gameController = gameController.getGameController();
        this.stageController = stageController.getStageController();
        this.gameState = new TetrisGameState(playerNo, playerType);
        this.playerLogger = LoggerFactory.getLogger("PlayerController: " + getPlayerNo());
        this.gameEngine = new TetrisGameEngine(gameState);
        this.timeController = new TimeController(this);

        if (gameState.getPlayerNo() == 1) {
            this.playerView = this.stageController.player1View.getGameView();
        } else if (gameState.getPlayerNo() == 2) {
            this.playerView = this.stageController.player2View.getGameView();
        }
        this.playerView.injectPlayerController(this);
        this.playerView.injectGameController(gameController.getGameController());

        playerLogger.debug("Player Controller created: {}", this);
        playerLogger.trace("{} - GameController: {}", this, gameController);
        playerLogger.trace("{} - gameState: {}", this, gameState);
        playerLogger.trace("{} - gameEngine: {}", this, gameEngine);
        playerLogger.trace("{} - TimeController: {}", this, timeController);
        playerLogger.trace("{} - PlayerView: {}", this, playerView);
    }

    /**
     * Initialize the game UI for a new game
     */
    public void initializeGameUI() {
        playerLogger.debug("Initializing Player {} Game UI.", getPlayerNo());
        playerView.initGame();
        playerView.showTetromino(getActiveTetromino());
        gameState.setGameGrid(playerView.getGameGrid());
        gameEngine.setGameGrid(playerView.getGameGrid());
        configureNextGrid();
    }

    //TODO: add JavaDocs
    public void restartGame() {
        playerLogger.debug("Restarting Player {} Game.", getPlayerNo());
        stopGameTime();
        gameState.restartGame();
//        gameEngine.initializeGame(gameState);
//        gameEngine = new TetrisGameEngine(gameState);
    }

    /**
     * Update all game labels with current state
     */
    public void updateAllLabels() {
        updatePlayerScoreLabel(gameState.getCurrentScoreString());
        updateLinesClearedLabel(gameState.getLinesClearedString());
        updatePlayerNameLabel(gameState.getPlayerName());
        updatePlayerTypeLabel(gameState.getPlayerType());
    }
    
    /**
     * Update the current score label
     */
    public void updatePlayerScoreLabel(String score) {
        playerView.setPlayerGameScoreLabel(String.valueOf(score));
    }
    
    /**
     * Update the lines cleared label
     */
    public void updateLinesClearedLabel(String linesCleared) {
        playerView.setPlayerGameLinesClearedLabel(linesCleared);
    }
    
    /**
     * Update the current level label
     */
    public void updateLevelLabel(String level) {
        playerView.setPlayerGameLevelLabel(level);
    }
    
    /**
     * Update the player name labels
     */
    public void updatePlayerNameLabel(String playerName) {
        playerView.setPlayerGameNameLabel(playerName);
        playerView.setPlayerHighScoreNameLabel(playerName);
    }

    /**
     * Update the player type label
     */
    public void updatePlayerTypeLabel(String type) {
        playerView.setPlayerGameTypeLabel(type);
        playerView.setPlayerHighScoreTypeLabel(type);
    }

    /**
     * Configure the next block grid
     */
    public void configureNextGrid() {
        playerView.reconfigureNextGrid(gameState.getNextTetromino());
    }

    /**
     * Show a tetromino on the game grid
     */
    public void showTetromino(Tetromino tetromino) {
        playerView.showTetromino(tetromino);
    }


    // Game state management methods
    //TODO: add JavaDocs
    public void startGame() {
        playerLogger.debug("Start Game.");
        gameState.setPlayerName(getPlayerName());
        gameState.setGameStatus(TetrisGameState.GameStatus.PLAYING);
        timeController.start();
        timeController.resume();
    }

    /**
     * Handle pause game UI changes
     */
    public void pauseGame() {
        playerLogger.debug("Pause Game.");
        playerView.pauseGame();
        gameState.setGameStatus(TetrisGameState.GameStatus.PAUSED);
        timeController.pause();
    }
    
    /**
     * Handle resume game UI changes
     */
    public void resumeGame() {
        playerLogger.debug("Resume Game.");
        playerView.resumeGame();
        gameState.setGameStatus(TetrisGameState.GameStatus.PLAYING);
        timeController.resume();
    }

    /**
     * Handle Game Over UI changes
     */
    public void gameOver() {
        playerLogger.debug("Game Over!");
        gameState.setGameStatus(TetrisGameState.GameStatus.GAME_OVER);
        timeController.stop();
    }
    
    /**
     * Handle game over scenario
     */
    public void handleGameOver(boolean isNewHighScore) {
        playerLogger.debug("Handling Game Over.");
        if (isNewHighScore) {
            handleNewHighScore();
        }
        playerView.gameOver(isNewHighScore);
    }
    
    /**
     * Handle new high score scenario
     */
    private void handleNewHighScore() {
        String playerName = gameState.getPlayerName();
        String type = gameState.getPlayerType();
        int score = gameState.getCurrentScore();
        playerLogger.debug("Handling New High Score by {}!!! Score: {}", playerName, score);

        int position = highScoresModel.addHighScore(playerName, score, type);
        stageController.highScoresView.updateHighScores(highScoresModel.getHighScores());

        String scoreText = formatScorePosition(position, score);
        playerView.setPlayerHighScoreScoreLabel(scoreText);
    }
    
    /**
     * Format the score position text (1st, 2nd, 3rd, etc.)
     */
    private String formatScorePosition(int position, int score) {
        playerLogger.debug("Formatting Score Position.");
        String suffix = switch (position) {
            case 1 -> "st";
            case 2 -> "nd";
            case 3 -> "rd";
            default -> "th";
        };
        return position + suffix + ": " + score;
    }

    //TODO: add param details
    /**
     * Checks for collision between the Active Tetromino and other Tetromino's, or the bottom of the Game Grid.
     * @param x
     * @param y
     * @param shape
     * @return
     */
    public boolean checkCollision(int x, int y, int[][] shape) {
        playerLogger.trace("Checking for collision.");
        return gameEngine.checkCollision(x, y, shape);
    }

    // Delegation methods for compatibility with existing TimeController

    /**
     * Gets the Active Tetromino for the player from the Players GameState.
     * @return
     * The Active Tetromino
     */
    public Tetromino getActiveTetromino() {
        playerLogger.trace("Getting Active Tetromino.");
        return gameState.getActiveTetromino();
    }

    /**
     * Gets the Next Tetromino for the player.
     * @return
     * The Next Tetromino
     */
    public Tetromino getNextTetromino() {
        playerLogger.debug("Getting Next Tetromino.");
        return gameState.getNextTetromino();
    }

    /**
     * Sets the Active Tetromino in position on the Game Grid once it is unable to move down further, and Triggers creation of new Tetromino.
     */
    public void setTetrominoPosition() {
        playerLogger.info("Piece hit bottom or another piece - spawning new one.");
        boolean isRowsCleared = gameEngine.clearFullRows(gameState.getGameGrid().getGrid());

        if (isRowsCleared) {
            playerLogger.debug("Rows have been cleared");
            updatePlayerScoreLabel(gameState.getCurrentScoreString());
            updateLinesClearedLabel(gameState.getLinesClearedString());
        }

        if (!gameEngine.spawnNextTetromino()) {
            playerLogger.debug("Unable to add new Tetromino to Game Grid. GameOver!");
            endGame();
        } else {
            if (gameState.isCreateTetrominoRequired()) {
                playerLogger.debug("New Tetromino Required. Tetrominos array size: {}", gameState.getTetrominosSize());
                gameController.createNewTetromino();
            }
            playerLogger.debug("New Tetromino Not Required. Tetrominos array size: {}", gameState.getTetrominosSize());
            showTetromino(getActiveTetromino());
            configureNextGrid();
        }
    }

    /**
     * Updates the position of the Active Tetromino on the current Game Grid.
     * @param direction
     * The direction to move the Tetromino
     */
    public void updateActiveTetrominoOnGrid(String direction) {
        playerLogger.trace("Updating Tetromino to move: {}", direction);
        // For compatibility with existing TimeController - delegate to UI
        // This could be improved by having the engine handle visual updates directly
        Tetromino tetromino = getActiveTetromino();

        switch (direction) {
            case "down" -> {
                tetromino.setY(tetromino.getY());
                for (javafx.scene.layout.Pane block : tetromino.getShapePanes()) {
                    int currentRow = javafx.scene.layout.GridPane.getRowIndex(block);
                    javafx.scene.layout.GridPane.setRowIndex(block, currentRow + 1);
                }
            }
            case "left" -> {
                tetromino.setX(tetromino.getX());
                for (javafx.scene.layout.Pane block : tetromino.getShapePanes()) {
                    int currentCol = javafx.scene.layout.GridPane.getColumnIndex(block);
                    javafx.scene.layout.GridPane.setColumnIndex(block, currentCol - 1);
                }
            }
            case "right" -> {
                tetromino.setX(tetromino.getX());
                for (javafx.scene.layout.Pane block : tetromino.getShapePanes()) {
                    int currentCol = javafx.scene.layout.GridPane.getColumnIndex(block);
                    javafx.scene.layout.GridPane.setColumnIndex(block, currentCol + 1);
                }
            }
        }
    }

    /**
     * Adds the given Tetromino to the Tetrominos Array in the Players Game State.
     * @param tetromino
     * the New Tetromino to add
     */
    public void addNewTetromino(Tetromino tetromino) {
        gameState.addNewTetromino(tetromino);
        playerLogger.debug("New Tetromino added to GameState Tetromino's array: {}", tetromino);
    }

    /**
     * Trigger Game Over when a new Tetromino can not be added to the Game Grid
     */
    public void endGame() {
        boolean isNewHighScore = isNewHighScore(gameState.getCurrentScore());

        if (isNewHighScore) {
            playerLogger.debug("End Game, HighScore.");
            gameOver();
            handleGameOver(true);
        } else {
            playerLogger.debug("End Game.");
            gameOver();
            handleGameOver(false);
        }
    }

    //Methods: Movement
    /**
     * Attempts to move the Active Tetromino Left on the Game Grid.
     */
    public void moveLeft() {
        playerLogger.trace("Player {} move left.", getPlayerNo());
        if (gameEngine.moveLeft()) {
            updateActiveTetrominoOnGrid("left");
        }
    }

    /**
     * Attempts to move the Active Tetromino Right on the Game Grid.
     */
    public void moveRight() {
        playerLogger.trace("Player {} move right.", getPlayerNo());
        if (gameEngine.moveRight()) {
            updateActiveTetrominoOnGrid("right");
        }
    }

    /**
     * Attempts to move the Active Tetromino Down on the Game Grid.
     */
    public void moveDown() {
        playerLogger.trace("Player {} move down.", getPlayerNo());
        if (gameEngine.moveDown()) {
            updateActiveTetrominoOnGrid("down");
        } else {
            setTetrominoPosition();
        }
    }

    /**
     * Attempts to rotate the Active Tetromino on the Game Grid.
     */
    public void rotate() {
        playerLogger.trace("Player {} move rotate.", getPlayerNo());
        gameEngine.rotate();
    }

    /**
     * Drops the Active Tetromino to the lowest row on the Game Grid.
     */
    public void drop() {
        playerLogger.trace("Player {} move drop.", getPlayerNo());
        // Drop the piece step by step, updating UI for each movement
        while (gameEngine.moveDown()) {
            updateActiveTetrominoOnGrid("down");
        }
        // Once the piece can't move down anymore, lock it in place
        setTetrominoPosition();
    }


    //Methods:
    /**
     * Check if current score qualifies as a high score
     */
    public boolean isNewHighScore(int score) {
        playerLogger.debug("Checking if a new High Score has been reached.");
        return highScoresModel.checkHighScore(score);
    }
    
    /**
     * Get the player name from the UI
     */
    public String getPlayerName() {
        return gameState.getPlayerName();
    }

    /**
     * Get the player name from the UI
     */
    public void setPlayerName(String playerName) {
        gameState.setPlayerName(playerName);
    }

    /**
     * Get the player number from the current GameState
     */
    public int getPlayerNo() {
        return gameState.getPlayerNo();
    }

    /**
     * Get the player name from the UI
     */
    public String getPlayerType() {
        return gameState.getPlayerType();
    }

    // Getters for compatibility

    public PlayerView getPlayerView() {
        return playerView;
    }

    public Integer getLinesCleared() {
        return gameState.getLinesCleared();
    }

    public String getLinesClearedString() {
        return gameState.getLinesClearedString();
    }

    public String getLevelString() {
        return gameState.getCurrentLevel().toString();
    }

    public String getScoreString() {
        return gameState.getCurrentScoreString();
    }

    public void stopGameTime() {
        timeController.stop();
        timeController.reset();
    }

    public boolean isGameOver() {
        return  gameState.isGameOver();
    }
}