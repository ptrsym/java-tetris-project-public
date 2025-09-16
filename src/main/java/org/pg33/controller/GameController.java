package org.pg33.controller;

import javafx.fxml.FXML;
import org.pg33.controller.input.TetrisInputHandler;
import org.pg33.controller.ui.PlayerController;
import org.pg33.engine.TetrisGameEngine;
import org.pg33.model.SettingsModel;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.pg33.controller.SoundController;

/**
 * Refactored GameController that acts as a coordinator between the game engine, 
 * UI controller, game state, and input handler. No longer a god object - 
 * responsibilities are properly separated.
 */
public class GameController implements TetrisInputHandler.InputCommandHandler {
    /**
     * The Logger for this class.
     */
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    
    // Composed components - no longer god object
    private TetrisGameEngine gameEngine;
    private TetrisInputHandler inputHandler;
    private TetrisGameState gameState;
    private TimeController timeController;
    private PlayerController player1;
    private PlayerController player2;

    // Dependencies
    private final SettingsModel settingsModel = SettingsModel.getInstance();
    private StageController stageController;
    
    @FXML
    private void initialize() {
        logger.debug("GameController initialized starting game");
        initGame();
    }
    
    /**
     * Initialize a new game by setting up all components
     */
    public void initGame() {
        stageController.loadGameView();
        player1 = new PlayerController(stageController.getStageController(), 1);

        // Initialize game state
        gameState = player1.getGameState();
        
        // Initialize game engine
        gameEngine = player1.getGameEngine();

        // Reset time controller
        timeController = new TimeController(this);

        // Initialize input handler
        inputHandler = new TetrisInputHandler(this);

        // Setup UI when stage controller is available
        if (stageController != null) {
            setupUI();
        }
        
        logger.debug("Game initialization complete");
    }

    public GameController getGameController() {
        return this;
    }

    /**
     * Setup UI components after stage controller is injected
     */
    private void setupUI() {

        stageController.changeSceneTo("Game");

        // Initialize UI controller
        player1.initializeGameUI(getActiveTetromino());

        // Configure next grid
        configureNextGrid(player1);
        
        // Update UI with initial state
        updateUILabels(player1);
    }

    /**
     * Configure the next tetromino grid
     */
    private void configureNextGrid(PlayerController player) {
        player.configureNextGrid();
    }
    
    /**
     * Update UI elements from current game state
     */
    private void updateUILabels(PlayerController player) {
        player.updateAllLabels();
    }

    
    // Delegation methods for compatibility with existing TimeController
    public Tetromino getActiveTetromino() {
        return gameEngine.getActiveTetromino();
    }

    public Tetromino getNextTetromino() {
        return gameEngine.getNextTetromino();
    }
    
    public boolean checkCollision(int x, int y, int[][] shape) {
        return gameEngine.checkCollision(x, y, shape);
    }
    
    public void setTetrominoPosition() {
        logger.info("Piece hit bottom or another piece - spawning new one.");
        int rowsCleared = gameEngine.clearFullRows(gameState.getGameGrid().getGrid());
        SoundController.getInstance().playEffect(SoundController.Effect.CLICK);
        
        if (rowsCleared > 0) {
            gameState.addLinesCleared(rowsCleared);
            player1.updateScoreLabel(gameEngine.getCurrentScore());
            player1.updateLinesClearedLabel(gameState.getLinesClearedString());
            SoundController.getInstance().playEffect(SoundController.Effect.FEEDBACK);
        }
        
        if (!gameEngine.spawnNextTetromino()) {
            endGame();
        } else {
            player1.showTetromino(gameEngine.getActiveTetromino());
            configureNextGrid(player1);
        }
    }
    
    public void updateActiveTetrominoOnGrid(String direction) {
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
//        stageController.layout();
        player1.setGameGridFocus();
    }
    
    // InputCommandHandler implementation
    @Override
    public void moveLeft() {
        if (gameEngine.moveLeft()) {
            updateActiveTetrominoOnGrid("left");
        }
    }
    
    @Override
    public void moveRight() {
        if (gameEngine.moveRight()) {
            updateActiveTetrominoOnGrid("right");
        }
    }
    
    @Override
    public void moveDown() {
        if (gameEngine.moveDown()) {
            updateActiveTetrominoOnGrid("down");
        } else {
            setTetrominoPosition();
        }
    }
    
    @Override
    public void rotate() {
        gameEngine.rotate();
    }
    
    @Override
    public void drop() {
        // Drop the piece step by step, updating UI for each movement
        while (gameEngine.moveDown()) {
            updateActiveTetrominoOnGrid("down");
        }
        // Once the piece can't move down anymore, lock it in place
        setTetrominoPosition();
    }
    
    @Override
    public void togglePause() {
        if (timeController.getPaused()) {
            resumeGame();
            player1.resumeGame();
        } else {
            pauseGame();
            player1.pauseGame();
        }
    }

    @Override
    public void toggleMusic() {
        if(!gameState.isPaused()) return;

        boolean enabled = !settingsModel.getMusicEnabled();
        settingsModel.setMusicEnabled(enabled);

        if (enabled) {
            SoundController.getInstance().playMusic(SoundController.Music.THEME);
        } else {
            SoundController.getInstance().stopMusic();
        }
    }

    @Override
    public void toggleSoundFX(){
        if (!gameState.isPaused()) return;

        boolean enabled = !settingsModel.getSoundFXEnabled();
        settingsModel.setSoundFXEnabled(enabled);

        if(enabled) {
            SoundController.getInstance().playEffect(SoundController.Effect.FEEDBACK);
        }
    }
    
    /**
     * Inject the stage controller
     */
    public void injectStageController(StageController stageController) {
        this.stageController = stageController;
        logger.debug("Stage Controller Loaded: {}", this.stageController);
        
        // Setup UI now that we have the stage controller
        if (gameState != null) {
            setupUI();
        }
    }
    
    // Game state management methods
    public void startGame() {
        gameState.setPlayerName(player1.getPlayerName());
        gameState.setGameStatus(TetrisGameState.GameStatus.PLAYING);
        timeController.start();
        timeController.resume();
        
        stageController.getScene().setOnKeyPressed(event -> {
            if (inputHandler != null) {
                inputHandler.handleKeyPress(event);
            }
        });
        
        player1.setGameGridFocus();
    }
    
    public void restartGame() {
        timeController.stop();
        timeController.reset();
        initGame();
    }
    
    public void pauseGame() {
        gameState.setGameStatus(TetrisGameState.GameStatus.PAUSED);
        timeController.pause();
    }
    
    public void resumeGame() {
        gameState.setGameStatus(TetrisGameState.GameStatus.PLAYING);
        timeController.resume();
    }
    
    public void quitToMainMenu() {
        timeController.stop();
        timeController.reset();
        stageController.changeSceneTo("MainMenu");
    }
    
    public void gameOver() {
        gameState.setGameStatus(TetrisGameState.GameStatus.GAME_OVER);
        timeController.stop();
    }
    
    public void endGame() {
//        gameState.setPlayerName(player1.getPlayerName());
        boolean isNewHighScore = player1.isNewHighScore(gameEngine.getCurrentScore());
        
        if (isNewHighScore) {
            gameOver();
            player1.handleGameOver(gameState, true);
        } else {
            gameOver();
            player1.handleGameOver(gameState, false);
        }
    }
    
    // Level management
    public void cLevel(int clevel) {
        int cLevel;
        cLevel = clevel;
        player1.updateLevelLabel(String.valueOf(cLevel));
    }
    
    // Getters for compatibility
    public int getCurrentScore() {
        return gameEngine.getCurrentScore();
    }
    
    public Integer getLinesCleared() {
        return gameState.getLinesCleared();
    }
    
    public String getLinesClearedString() {
        return gameState.getLinesClearedString();
    }
}
