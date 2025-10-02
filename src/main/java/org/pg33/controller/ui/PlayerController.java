package org.pg33.controller.ui;

import javafx.application.Platform;
import javafx.scene.layout.Pane;
import org.pg33.Tetris;
import org.pg33.controller.GameController;
import org.pg33.controller.SoundController;
import org.pg33.controller.TimeController;
import org.pg33.engine.TetrisGameEngine;
import org.pg33.external.*;
import org.pg33.model.SettingsModel;
import org.pg33.model.Sound.SoundEffect;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.HighScoresModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.PlayerView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.pg33.model.game.TetrisGameState.GameStatus.*;

/**
 * Controller responsible for controlling and co-ordinating the players game.
 * <p>
 * Co-ordinates between the PlayerView, TetrisGameEngine, TimeController, TetrisGameState.
 */
public class  PlayerController {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final PlayerView playerView;
    private final TetrisGameState gameState;
    private final TetrisGameEngine gameEngine;
    private final TimeController timeController;
    private final GameController gameController;
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <p>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;
    private final HighScoresModel highScoresModel;


    /**
     * Creates a PlayerController for the Player Number Given and setups required Objects for the Game to play.
     * @param gameController The GameController for the Players current Game.
     * @param playerView The PlayerView for the Player
     * @param playerNo The Number for the Player
     * @param playerType The Player Type for the Player
     * @param gameGridCols The number of columns wide the GameGrid will be
     * @param gameGridRows The number of rows high the GameGrid will be
     */
    public PlayerController(
            GameController gameController,
            PlayerView playerView,
            int playerNo, String playerType,
            int gameGridCols,
            int gameGridRows)
    {
        logger.debug("Creating Player {} PlayerController.", playerNo);
        this.gameController = gameController;
        this.gameState = new TetrisGameState(playerNo, playerType, gameGridCols, gameGridRows);
        this.playerLogger = LoggerFactory.getLogger(this.getClass() + ": " + getPlayerNo());
        this.gameEngine = new TetrisGameEngine(this, gameState );
        this.timeController = new TimeController(this, this.gameState.getStartLevel());
        this.playerView = playerView;
        this.playerView.injectPlayerController(this);
        this.playerView.injectGameController(gameController);
        this.highScoresModel = HighScoresModel.getInstance();


        playerLogger.debug("Player Controller created: {}", this);
        playerLogger.trace("{} - GameController: {}", this, this.gameController);
        playerLogger.trace("{} - gameState: {}", this, this.gameState);
        playerLogger.trace("{} - gameEngine: {}", this, this.gameEngine);
        playerLogger.trace("{} - TimeController: {}", this, this.timeController);
        playerLogger.trace("{} - PlayerView: {}", this,this. playerView);
    }

    /**
     * Creates a PlayerController for the Player Number Given and setups required Objects for the Game to play.
     * @param gameController The GameController for the Players current Game.
     * @param playerView The PlayerView for the Player
     * @param playerNo The Number for the Player
     */
    public PlayerController(
            GameController gameController,
            PlayerView playerView,
            int playerNo)
    {
        logger.debug("Creating Player {} from SettingsModel PlayerController.", playerNo);
        this.gameController = gameController;
        this.gameState = new TetrisGameState(playerNo, SettingsModel.getInstance());
        this.playerLogger = LoggerFactory.getLogger(this.getClass() + ": " + getPlayerNo());
        this.gameEngine = new TetrisGameEngine(this, gameState);
        this.timeController = new TimeController(this, this.gameState.getStartLevel());
        this.playerView = playerView;
        this.playerView.injectPlayerController(this);
        this.playerView.injectGameController(gameController);
        this.highScoresModel = HighScoresModel.getInstance();

        playerLogger.debug("Player Controller created: {}", this);
        playerLogger.trace("{} - GameController: {}", this, this.gameController);
        playerLogger.trace("{} - gameState: {}", this, this.gameState);
        playerLogger.trace("{} - gameEngine: {}", this, this.gameEngine);
        playerLogger.trace("{} - TimeController: {}", this, this.timeController);
        playerLogger.trace("{} - PlayerView: {}", this,this. playerView);
    }


    /**
     * Updates the current level label in the GameDetails Pane.
     * @param level The current Game level to update the Level Label to as a {@code String}
     */
    public void updateLevelLabel(String level) {
        playerView.setPlayerGameLevelLabel(level);
    }

    // Game state management methods
    /**
     * Initialize the game UI for a new game.
     */
    public void initializeGameUI() {
        playerLogger.debug("Initializing Player {} Game UI.", getPlayerNo());
        playerView.initGameUI();
        playerView.reconfigureGameGrid(gameState.getGameGridCols(), gameState.getGameGridRows());
        playerView.showTetromino(getActiveTetromino());
        gameState.setGameGrid(playerView.getGameGrid());
        gameEngine.setGameGrid(playerView.getGameGrid());
        playerView.reconfigureNextGrid(gameState.getNextTetromino());
    }

    /**
     * Resets Players GameState for a new game.
     */
    public void restartGame() {
        playerLogger.debug("Restarting Player {} Game.", getPlayerNo());
        stopGameTime();
        gameState.restartGame();
        timeController.updateInterval(gameState.getStartLevel());
    }

    /**
     * Triggers the Player game to start.
     */
    public void startGame() {
        playerLogger.debug("Start Game.");
        gameState.setPlayerName(getPlayerName());
        gameState.setGameStatus(PLAYING);
        timeController.start();
        gameState.setGameStatus(PLAYING);
    }

    /**
     * Handle pause game UI changes
     */
    public void pauseGame() {
        playerLogger.debug("Pause Game.");
        playerView.pauseGame();
        gameState.setGameStatus(PAUSED);
    }

    /**
     * Handle resume game UI changes
     */
    public void resumeGame() {
        playerLogger.debug("Resume Game.");
        playerView.resumeGame();
        gameState.setGameStatus(PLAYING);
    }

    /**
     * Handle Game Over UI changes
     */
    public void gameOver() {
        playerLogger.debug("Game Over!");
        gameState.setGameStatus(GAME_OVER);
        timeController.stop();
        gameState.setGameStatus(GAME_OVER);
    }

    /**
     * Handle game over scenario
     * @param isNewHighScore {@code boolean} indicating whether a new High Score was achieved or not.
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

        //Add the new High Score to the HighScoresModel
        int position = highScoresModel.addHighScore(playerName, score, type);

        //Update the HighScore Game Over screen to display the new High Score and it's position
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

    /**
     * Uses the GameEngine to check if the given position and shape would collide with existing blocks or boundaries
     * @param x The {@code x} value of the Tetromino which corresponds to the Column on the grid
     * @param y The {@code y} value of the Tetromino which corresponds to the Row on the grid
     * @param blockShape The {@code blockShape} value of the Tetromino which defines the block locations of the Tetromino's Shape
     * @return
     *     {@code true} if Tetromino has no Collision
     *     {@code false} if Tetromino Collides when trying to move
     */
    public boolean checkBlockCollision(int x, int y, Pane[][] blockShape) {
        playerLogger.trace("Checking for collision.");
        return gameEngine.checkCollision(x, y, blockShape);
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
     * Returns the underlying game grid for this player.
     * @return the player's GameGrid instance
     */
    public GameGrid getGameGrid() {
        return gameState.getGameGrid();
    }

    /**
     * Sets the Active Tetromino in position on the Game Grid once it is unable to move down further, and Triggers creation of new Tetromino.
     */
//    public void setTetrominoPosition() {
//        playerLogger.info("Piece hit bottom or another piece - spawning new one.");
//
//        boolean isRowsCleared = gameEngine.clearFullRows(gameState.getGameGrid().getGrid());
//        SoundController.getInstance().playEffect(SoundController.Effect.CLICK);
//
//        if (isRowsCleared) {
//            playerLogger.debug("Rows have been cleared");
//            playerView.setPlayerGameScoreLabel(String.valueOf(gameState.getCurrentScoreString()));
//            playerView.setPlayerGameLinesClearedLabel(gameState.getLinesClearedString());
//            SoundController.getInstance().playEffect(SoundController.Effect.FEEDBACK);
//        }
//
//        if (!gameEngine.spawnNextTetromino()) {
//            playerLogger.debug("Unable to add new Tetromino to Game Grid. GameOver!");
//            endGame();
//        } else {
//            if (gameState.isCreateTetrominoRequired()) {
//                playerLogger.debug("New Tetromino Required. Tetrominos array size: {}", gameState.getTetrominosSize());
//                gameController.createNewTetromino(this);
//            }
//            playerLogger.debug("New Tetromino Not Required. Tetrominos array size: {}", gameState.getTetrominosSize());
//            playerView.showTetromino(getActiveTetromino());
//            playerView.reconfigureNextGrid(gameState.getNextTetromino());
//        }
//        gameController.onPlayerPieceSpawned(this);
//        timeController.resetTicks();
//    }

    public void setTetrominoPosition() {
        playerLogger.info("Piece hit bottom or another piece - finalizing.");
        //Removes the First Index ([0] Active Tetromino) from the Array. This causes the Second Index ([1] Next Tetromino) to move to Index [0]
        gameState.removeActiveTetromino();

        // Prepare the continuation that spawns the next piece, updates UI and resets ticks.
        Runnable continuation = () -> {
            // This runs after any row-clear animation completes (or immediately if there were no rows).
            Platform.runLater(() -> { // ensure UI changes happen on FX thread
                // Update labels & play feedback if required
                playerView.setPlayerGameScoreLabel(String.valueOf(gameState.getCurrentScoreString()));
                playerView.setPlayerGameLinesClearedLabel(gameState.getLinesClearedString());

                // Spawn next tetromino or end the game
                if (!gameEngine.spawnNextTetromino()) {
                    playerLogger.debug("Unable to add new Tetromino to Game Grid. GameOver!");
                    endGame();
                    return;
                }

                // Create a new next tetromino in controller if required
                if (gameState.isCreateTetrominoRequired()) {
                    playerLogger.debug("New Tetromino Required. Tetrominos array size: {}", gameState.getTetrominosSize());
                    gameController.createNewTetromino(this);
                }

                playerLogger.debug("New Tetromino Not Required. Tetrominos array size: {}", gameState.getTetrominosSize());
                playerView.showTetromino(getActiveTetromino());
                playerView.reconfigureNextGrid(gameState.getNextTetromino());

                // Notify and reset ticks
                gameController.onPlayerPieceSpawned(this);
                timeController.resetTicks();

                // Play feedback sound
                SoundController.getInstance().playEffect(org.pg33.controller.SoundController.Effect.CLICK);
            });
        };

        // ask engine to clear rows and pass continuation rowsFound value not needed at this time.
        // If no rows were cleared, then clearFullRows ran the continuation synchronously.
        // If rowsFound == true the continuation will be executed after animation finishes.

        boolean rowsFound = gameEngine.clearFullRows(gameState.getGameGrid().getGrid(), continuation);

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
            SoundEffect.EffectSound.GAME_OVER_HIGH_SCORE.play();
        } else {
            playerLogger.debug("End Game.");
            gameOver();
            handleGameOver(false);
            SoundEffect.EffectSound.GAME_OVER.play();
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
        if (!gameEngine.isAnimating) {

            if (gameEngine.moveDown()) {
                updateActiveTetrominoOnGrid("down");
            } else {
                setTetrominoPosition();
            }
        }
    }

    /**
     * Attempts to rotate the Active Tetromino on the Game Grid.
     */
    public void rotate() {
        playerLogger.trace("Player {} move rotate.", getPlayerNo());
        gameEngine.rotate();
        SoundController.getInstance().playEffect(SoundController.Effect.ROTATE);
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
        SoundController.getInstance().playEffect(SoundController.Effect.DROP);
    }

    //Methods:
    /**
     * Check if current score qualifies as a high score
     * @param score The Players score to check
     * @return
     *     {@code true} if score is a new HighScore
     *     {@code false} if score is NOT a new HighScore
     */
    public boolean isNewHighScore(int score) {
        playerLogger.debug("Checking if a new High Score has been reached.");
        return highScoresModel.checkHighScore(score);
    }
    
    /**
     * Returns the player name from the Players GameState as a {@code String}.
     * @return
     *     The Players Name as a {@code String}
     */
    public String getPlayerName() {
        return gameState.getPlayerName();
    }

    /**
     * Set the player name in the Players GameState as a {@code String}.
     * @param playerName The Players Name as a {@code String}
     */
    public void setPlayerName(String playerName) {
        gameState.setPlayerName(playerName);
    }

    /**
     * Returns the player number from the Players GameState.
     * @return
     *     The Players Number as an {@code int}
     */
    public int getPlayerNo() {
        return gameState.getPlayerNo();
    }

    /**
     * Returns the player name from the Players GameState as a {@code String}.
     * @return
     *     The Players Player Type as a {@code String}
     */
    public String getPlayerType() {
        return gameState.getPlayerType();
    }

    // Getters for compatibility
    /**
     * Returns the number of line cleared by the player number from the Players GameState as an {@code int}.
     * @return
     *     The number of line cleared as an {@code int}
     */
    public Integer getLinesCleared() {
        return gameState.getLinesCleared();
    }

    /**
     * Returns the number of line cleared by the player number from the Players GameState as a {@code String}.
     * @return
     *     The number of line cleared as a {@code String}
     */
    public String getLinesClearedString() {
        return gameState.getLinesClearedString();
    }

    /**
     * Returns the current level of the Players Game from the Players GameState as a {@code String}.
     * @return
     *     The current game level as a {@code String}
     */
    public String getLevelString() {
        return String.valueOf(gameState.getCurrentLevel());
    }

    /**
     * Returns the Players current score from the Players GameState as a {@code String}.
     * @return
     *     The Players current score as a {@code String}
     */
    public String getScoreString() {
        return gameState.getCurrentScoreString();
    }

    /**
     * Returns the Players Game's current play Status.
     * @return The {@code GameStatus Enum} of the Players current Game
     */
    public TetrisGameState.GameStatus getGameStatus() {
        return gameState.getGameStatus();
    }

    /**
     * Sets gamestate.
     */

    public void setGameState(TetrisGameState.GameStatus gameStatus) {
        gameState.setGameStatus(gameStatus);
    }

    /**
     * Stops the TimeController for the Players current Game.
     */
    public void stopGameTime() {
        timeController.stop();
        timeController.resetTicks();
    }

    /**
     * Check if the Players Game is in a Game Over State.
     * @return
     *     {@code true} if Game Over
     *     {@code false} if NOT Game Over
     */
    public boolean isGameOver() {
        return  gameState.isGameOver();
    }

    public void updateTimeControllerInterval(int newLevel) {
        timeController.updateInterval(newLevel);
    }

    private ServerMonitor serverMonitor;
    public void ServerMonitorStart() { boolean extendedPlayEnabled = SettingsModel.getInstance().getExtendedPlayEnabled();

        if (extendedPlayEnabled && "External".equalsIgnoreCase(getPlayerType())) {
            ServerConnectionControllor connection = new ServerConnectionControllor();
            MoveHandler moveHandler = new MoveHandler(this);
            GameState gameStateProvider = new DefaultGameState(
                    gameState.getGameGrid(),
                    gameState.getActiveTetromino(),
                    gameState.getNextTetromino()
            );

            serverMonitor = new ServerMonitor(connection, moveHandler, gameStateProvider, this, gameState);
            serverMonitor.start();
            Tetris.addThread(Thread.startVirtualThread(serverMonitor));
            logger.info("ServerMonitor started for Player {} (External)", getPlayerNo());
        }
    }

    public void activateServerMonitor() {
        if (serverMonitor != null) {
            serverMonitor.setGameStarted(true);
            logger.info("ServerMonitor activated for Player {}", getPlayerNo());
        }
    }
    public void applyOpMove(OpMove move) {
        Tetromino tetromino = getActiveTetromino();
        if (tetromino == null) {
            playerLogger.warn("No active Tetromino to apply move.");
            return;
        }
        int targetX = move.getOpX();
        for (int i = 0; i < move.getOpRotate(); i++) {
            rotate();
        }
        while (tetromino.getX() > targetX) {
            moveLeft();
        }
        while (tetromino.getX() < targetX) {
            moveRight();
        }
        drop();
        playerLogger.info("Executed OpMove: targetX={}, rotations={}, dropped", targetX, move.getOpRotate());
    }

    public TetrisGameState getGameState() {
        return this.gameState;
    }

    public void updateExternalConnectionStatus(boolean connected) {
        if (connected) {
            playerView.setPlayerGameTypeLabelColour("green");
        } else {
            playerView.setPlayerGameTypeLabelColour("red");
        }
    }
}
