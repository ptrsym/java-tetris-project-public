package org.pg33.controller;

import javafx.fxml.FXML;
import org.pg33.controller.input.TetrisInputHandler;
import org.pg33.controller.ui.TetrisUIController;
import org.pg33.engine.TetrisGameEngine;
import org.pg33.model.SettingsModel;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.GameView;
import org.pg33.view.HighScoresView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Refactored GameController that acts as a coordinator between the game engine, 
 * UI controller, game state, and input handler. No longer a god object - 
 * responsibilities are properly separated.
 */
public class GameController extends ConfigurationController implements TetrisInputHandler.InputCommandHandler {
    /**
     * The Logger for this class.
     */
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    
    // Composed components - no longer god object
    private TetrisGameEngine gameEngine;
    private TetrisUIController uiController;
    private TetrisInputHandler inputHandler;
    private TetrisGameState gameState;
    private TimeController timeController;
    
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
        // Initialize game state
        gameState = new TetrisGameState();
        
        // Initialize game engine
        gameEngine = new TetrisGameEngine();
        
        // Reset time controller
        timeController = new TimeController(this);
        
        // Setup UI when stage controller is available
        if (stageController != null) {
            setupUI();
        }
        
        logger.debug("Game initialization complete");
    }
    
    /**
     * Setup UI components after stage controller is injected
     */
    private void setupUI() {
        HighScoresView highScoresView = stageController.highScoresView.getHighScoresView();
        GameView gameView = stageController.gameView.getGameView();
        gameView.injectGameController(this);
        
        // Initialize UI controller
        uiController = new TetrisUIController(gameView, highScoresView);
        uiController.initializeGameUI(gameState);
        
        // Initialize input handler
        inputHandler = new TetrisInputHandler(this);
        
        // Configure game grid
        GameGrid gameGrid = configureGameGrid();
        gameState.setGameGrid(gameGrid);
        gameEngine.setGameGrid(gameGrid);
        
        // Configure next grid
        configureNextGrid();
        
        // Update UI with initial state
        updateUIFromGameState();
    }
    
    /**
     * Configure the main game grid
     */
    private GameGrid configureGameGrid() {
        Tetromino activeTetromino = gameEngine.getActiveTetromino();
        uiController.configureGameGrid(
            settingsModel.getFieldWidth(), 
            settingsModel.getFieldHeight(), 
            activeTetromino
        );
        return uiController.getGameView().getGameGrid();
    }
    
    /**
     * Configure the next tetromino grid
     */
    private void configureNextGrid() {
        Tetromino nextTetromino = gameEngine.getNextTetromino();
        uiController.configureNextGrid(nextTetromino);
    }
    
    /**
     * Update UI elements from current game state
     */
    private void updateUIFromGameState() {
        uiController.updateAllLabels(gameState);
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
        
        if (rowsCleared > 0) {
            gameState.addLinesCleared(rowsCleared);
            uiController.updateScoreLabel(gameEngine.getCurrentScore());
            uiController.updateLinesClearedLabel(gameState.getLinesClearedString());
        }
        
        if (!gameEngine.spawnNextTetromino()) {
            endGame();
        } else {
            uiController.showTetromino(gameEngine.getActiveTetromino());
            configureNextGrid();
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
        uiController.setGameGridFocus();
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
            uiController.resumeGame();
        } else {
            pauseGame();
            uiController.pauseGame();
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
        gameState.setGameStatus(TetrisGameState.GameStatus.PLAYING);
        timeController.start();
        timeController.resume();
        
        stageController.getScene().setOnKeyPressed(event -> {
            if (inputHandler != null) {
                inputHandler.handleKeyPress(event);
            }
        });
        
        uiController.setGameGridFocus();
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
        gameState.setPlayerName(uiController.getPlayerName());
        boolean isNewHighScore = uiController.isNewHighScore(gameEngine.getCurrentScore());
        
        if (isNewHighScore) {
            gameOver();
            uiController.handleGameOver(gameState, true);
        } else {
            gameOver();
            uiController.handleGameOver(gameState, false);
        }
    }
    
    // Level management
    public void cLevel(double inter) {
        int cLevel = (int) ((120 - inter) / 10 + 1);
        uiController.updateLevelLabel(String.valueOf(cLevel));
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
