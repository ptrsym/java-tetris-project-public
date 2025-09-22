package org.pg33.controller;

import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import org.pg33.ai.AIManager;
import org.pg33.controller.input.TetrisInputHandler;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.SettingsModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.model.tetromino.TetrominoFactory;
import org.pg33.model.tetromino.TetrominoTypes;
import org.pg33.view.PlayerView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class that acts as a coordinator between the game engine, UI controller, Players GameState, and input handler.
 */
public class GameController implements TetrisInputHandler.InputCommandHandler {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(GameController.class);
    
    // Composed components - no longer god object
    private TetrisInputHandler inputHandler;
    private PlayerController player1;
    private PlayerController player2;
    private AIManager aiManager;

    private boolean isPlayer2Enabled;
    private boolean pause;

    // Dependencies
    private final SettingsModel settingsModel = SettingsModel.getInstance();
    private StageController stageController;
    
    @FXML
    private void initialize() {
        logger.debug("GameController initialized starting game");
        initGame();
    }


    /**
     * Initialize a new game and sets up all required components.
     */
    public void initGame() {
        isPlayer2Enabled = settingsModel.getExtendedPlayEnabled();
        logger.debug("Is Player 2 Enabled: {}", isPlayer2Enabled);

        stageController.loadGameView(isPlayer2Enabled, settingsModel.getFieldWidth(), settingsModel.getFieldHeight());


        this.player1 = new PlayerController(this,
                stageController.getStageController().player1View,
                1,
                settingsModel.getPlayer1Type(),
                settingsModel.getFieldWidth(),
                settingsModel.getFieldHeight()
        );

        if (isPlayer2Enabled) {
            this.player2 = new PlayerController(this,
                    stageController.getStageController().player2View,
                    2,
                    settingsModel.getPlayer2Type(),
                    settingsModel.getFieldWidth(),
                    settingsModel.getFieldHeight()
            );
        }

        createNewTetrominos(2);

        // Initialize input handler
        inputHandler = new TetrisInputHandler(this);
        
        // Initialize AI Manager after players are created
        aiManager = new AIManager(this);
        
        // Enable AI if Player 1 type is set to "AI" in settings
        boolean isPlayer1AI = "AI".equals(settingsModel.getPlayer1Type());
        aiManager.setEnabled(isPlayer1AI);
        
        logger.debug("AI Manager initialized. AI enabled: {}", isPlayer1AI);

        // Setup UI when stage controller is available
        setupUI();

        logger.debug("Game initialization complete");
    }

    public void restartGame() {
        if (isPlayer2Enabled) {
            if (player1.isGameOver() && player2.isGameOver()) {
                logger.debug("Restarting 2 Player Game.");
                player1.restartGame();
                player2.restartGame();
                createNewTetrominos(2);
                setupUI();
            }
        } else {
            logger.debug("Restarting Game.");
            player1.restartGame();
            createNewTetrominos(2);
            setupUI();
        }
        
        // Re-check AI setting after restart in case user changed settings
        if (aiManager != null) {
            boolean isPlayer1AI = "AI".equals(settingsModel.getPlayer1Type());
            aiManager.setEnabled(isPlayer1AI);
            logger.debug("AI setting refreshed on restart. AI enabled: {}", isPlayer1AI);
        }
    }

    /**
     * Triggers set up the Game UI components for the enabled Players.
     */
    private void setupUI() {
        // Initialize UI controllers for player1, and player 2 if enabled
        player1.initializeGameUI();
        if (isPlayer2Enabled) {
            player2.initializeGameUI();
        }
        // Change to Game Screen if not already on it
        if (!stageController.isCurrentScreen("Game")){
            stageController.changeScreenTo("Game");
        }
    }

    // InputCommandHandler implementation
    @Override
    public void moveLeft(KeyCode keyCode) {
        if (isPlayer2Enabled && keyCode.equals(KeyCode.LEFT) ) {
            player2.moveLeft();
        } else {
            player1.moveLeft();
        }
    }

    @Override
    public void moveRight(KeyCode keyCode) {
        if (isPlayer2Enabled && keyCode.equals(KeyCode.RIGHT) ) {
            player2.moveRight();
        } else {
            player1.moveRight();
        }
    }

    @Override
    public void moveDown(KeyCode keyCode) {
        if (isPlayer2Enabled && keyCode.equals(KeyCode.DOWN) ) {
            player2.moveDown();
        } else {
            player1.moveDown();
        }
    }

    @Override
    public void rotate(KeyCode keyCode) {
        if (isPlayer2Enabled && keyCode.equals(KeyCode.UP) ) {
            player2.rotate();
        } else {
            player1.rotate();
        }
    }

    @Override
    public void drop(KeyCode keyCode) {
        if (isPlayer2Enabled && keyCode.equals(KeyCode.CONTROL) ) {
            player2.drop();
        } else {
            player1.drop();
        }
    }

    @Override
    public void togglePause() {
        if (pause) {
            resumeGame();
        } else {
            pauseGame();
        }
    }

    @Override
    public void toggleMusic() {
//        if(!gameState.isPaused()) return;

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
//        if (!gameState.isPaused()) return;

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
    }
    
    // Game state management methods
    public void startGame() {
        stageController.getScene().setOnKeyPressed(event -> {
            if (inputHandler != null) {
                inputHandler.handleKeyPress(event);
            }
        });
        player1.startGame();
        if (isPlayer2Enabled) {
            player2.startGame();
        }
        pause = false;
    }

    /**
     * Creates new Tetromino's of the same shape but different instances of the objects for both players.
     */
    public void createNewTetromino() {
        if (isPlayer2Enabled) {
            TetrominoTypes.TetrominoType tetrominoType = TetrominoFactory.getRandomTetrominoType();

            Tetromino newPlayer1Tetromino = TetrominoFactory.createTetromino(tetrominoType, settingsModel.getFieldWidth());
            logger.debug("New Player1 Tetromino created: {}", newPlayer1Tetromino);
            player1.addNewTetromino(newPlayer1Tetromino);

            // create a New tetromino of the same type and add to Player2's Tetromino's Array.
            Tetromino newPlayer2Tetromino = TetrominoFactory.createTetromino(tetrominoType, settingsModel.getFieldWidth());
            logger.debug("New Player2 Tetromino created: {}", newPlayer2Tetromino);
            player2.addNewTetromino(newPlayer2Tetromino);
        } else {
            Tetromino newPlayer1Tetromino = TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth());
            logger.debug("New Player1 Tetromino created: {}", newPlayer1Tetromino);
            player1.addNewTetromino(newPlayer1Tetromino);
        }
        
        // Notify AI Manager of new piece for Player 1
        if (aiManager != null) {
            aiManager.onNewPiece();
        }

    }

    public void createNewTetrominos(int number) {
        for (int i = 0; i < number; i++) {
            logger.debug("Creating Tetromino: {}", i);
            createNewTetromino();
        }
    }
    
    public void pauseGame() {
        logger.debug("Pause Game.");
        player1.pauseGame();
        if (isPlayer2Enabled) {
            player2.pauseGame();
        }
        
        // Cancel any ongoing AI moves when pausing
        if (aiManager != null) {
            aiManager.cancelOngoing();
        }
        
        pause = true;
    }
    
    public void resumeGame() {
        logger.debug("Resume Game.");
        player1.resumeGame();
        if (isPlayer2Enabled) {
            player2.resumeGame();
        }
        pause = false;
    }
    
    public boolean quitToMainMenu(PlayerView playerView) {
        logger.debug("Confirm Quit.");
        if (isPlayer2Enabled) {
            if (player1.isGameOver() && player2.isGameOver()) {
                if (playerView.confirmQuitGame()) {
                    logger.debug("Quiting 2 Player Game.");
                    player1.stopGameTime();
                    player2.stopGameTime();
                    stageController.changeScreenTo("MainMenu");
                    return true;
                }
            }
        } else {
            if (playerView.confirmQuitGame()) {
                logger.debug("Quiting Game.");
                player1.stopGameTime();
                stageController.changeScreenTo("MainMenu");
                return true;
            }
        }
        return false;
    }
    
    // AI Control Methods
    
    /**
     * Enable or disable the AI for Player 1
     * Also updates the settings model to persist the choice
     * @param enabled true to enable AI, false to disable
     */
    public void setAIEnabled(boolean enabled) {
        if (aiManager != null) {
            aiManager.setEnabled(enabled);
            // Update settings model to persist choice
            settingsModel.setPlayer1Type(enabled ? "AI" : "Human");
            logger.info("AI set to: {} (settings updated)", enabled ? "enabled" : "disabled");
        }
    }
    
    /**
     * Check if AI is currently enabled
     * @return true if AI is enabled and functional
     */
    public boolean isAIEnabled() {
        return aiManager != null && aiManager.isEnabled();
    }
    
    /**
     * Toggle AI on/off
     * Also updates the settings model to persist the choice
     */
    public void toggleAI() {
        if (aiManager != null) {
            boolean newState = !aiManager.isEnabled();
            setAIEnabled(newState); // Use setAIEnabled to also update settings
        }
    }
    
    /**
     * Check if the game is currently paused
     * @return true if game is paused
     */
    public boolean isPaused() {
        return pause;
    }
}
