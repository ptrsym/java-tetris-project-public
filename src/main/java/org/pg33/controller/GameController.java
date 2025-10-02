package org.pg33.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import org.pg33.Tetris;
import org.pg33.ai.AIManager;
import org.pg33.controller.input.TetrisInputHandler;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.SettingsModel;
import org.pg33.model.game.TetrisGameState;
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

    private Thread gameThread1;
    private Thread gameThread2;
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
                //Create a runnable and it's corresponding thread
        Runnable game1 = () -> {
            System.out.println(Thread.currentThread().getName() + " working...");
            // Setup UI when stage controller is available
            Platform.runLater(() -> {
                setupUI(player1);
                if ("External".equalsIgnoreCase(settingsModel.getPlayer1Type())) {
                    player1.ServerMonitorStart();
                    player1.activateServerMonitor();
                }
            });
            logger.debug("{} Game initialization complete", Thread.currentThread().getName());
        };
        gameThread1 = new Thread(game1, "Player1");

        if (isPlayer2Enabled) {
            this.player2 = new PlayerController(this,
                    stageController.getStageController().player2View,
                    2,
                    settingsModel.getPlayer2Type(),
                    settingsModel.getFieldWidth(),
                    settingsModel.getFieldHeight()
            );
            //Create a runnable and it's corresponding thread
            Runnable game2 = () -> {
                System.out.println(Thread.currentThread().getName() + " working...");
                // Setup UI when stage controller is available
                Platform.runLater(() -> {
                    setupUI(player2);
                    if ("External".equalsIgnoreCase(settingsModel.getPlayer2Type())) {
                        player2.ServerMonitorStart();
                        player2.activateServerMonitor();
                    }
                });
                logger.debug("{} Game initialization complete", Thread.currentThread().getName());
            };
            gameThread2 = new Thread(game2, "Player2");
        }

        createNewTetrominos(2);

        // Initialize input handler
        inputHandler = new TetrisInputHandler(this);

        // Initialize AI Manager after players are created
        aiManager = new AIManager(this);

        boolean isPlayer1AI = "AI".equals(settingsModel.getPlayer1Type());
        aiManager.registerPlayer(player1, 1, isPlayer1AI);

        if (isPlayer2Enabled) {
            boolean isPlayer2AI = "AI".equals(settingsModel.getPlayer2Type());
            aiManager.registerPlayer(player2, 2, isPlayer2AI);
            logger.debug("AI Manager initialized. Player1 AI: {}, Player2 AI: {}", isPlayer1AI, isPlayer2AI);
        } else {
            logger.debug("AI Manager initialized. Player1 AI: {}", isPlayer1AI);
        }

        //start the join the threads
        gameThread1.start();
//        Tetris.addThread(Thread.startVirtualThread(gameThread1));

        if(isPlayer2Enabled){
            gameThread2.start();
//            Tetris.addThread(Thread.startVirtualThread(gameThread2));
        }
    }

    public void restartGame() {
        if (isPlayer2Enabled) {
            if (player1.isGameOver() && player2.isGameOver()) {
                logger.debug("Restarting 2 Player Game.");
                player1.restartGame();
                player2.restartGame();
                createNewTetrominos(2);
                setupUI(player1);
                setupUI(player2);
            }
        } else {
            logger.debug("Restarting Game.");
            player1.restartGame();
            createNewTetrominos(2);
            setupUI(player1);
        }

        // Re-check AI setting after restart in case user changed settings
        if (aiManager != null) {
            boolean isPlayer1AI = "AI".equals(settingsModel.getPlayer1Type());
            aiManager.setEnabled(1, isPlayer1AI);

            if (isPlayer2Enabled) {
                boolean isPlayer2AI = "AI".equals(settingsModel.getPlayer2Type());
                aiManager.setEnabled(2, isPlayer2AI);
                logger.debug("AI settings refreshed on restart. Player1 AI: {}, Player2 AI: {}", isPlayer1AI, isPlayer2AI);
            } else {
                logger.debug("AI settings refreshed on restart. Player1 AI: {}", isPlayer1AI);
            }
        }
    }

    /**
     * Triggers set up the Game UI components for the enabled Players.
     */
    private void setupUI(PlayerController player) {
        // Initialize UI controllers for player1, and player 2 if enabled
        player.initializeGameUI();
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

        if(isPlayer2Enabled) {
            if(player1.getGameStatus() == TetrisGameState.GameStatus.READY && player2.getGameStatus() == TetrisGameState.GameStatus.READY) {
                player1.startGame();
                player2.startGame();

                pause = false;

                if (aiManager != null) {
                    aiManager.onGameStarted();
                }
            }
        }else{
            player1.startGame();

            pause = false;

            if (aiManager != null) {
                aiManager.onGameStarted();
            }
        }


    }

    /**
     * Creates new Tetromino's of the same shape but different instances of the objects for both players.
     * This variant does not notify the AI manager (used during initial setup).
     */
    public void createNewTetromino() {
        createNewTetromino(null);
    }

    /**
     * Creates new Tetromino's of the same shape but different instances of the objects for both players.
     * @param triggeringPlayer the player whose active piece just changed, or {@code null} during pre-game setup
     */
    public void createNewTetromino(PlayerController triggeringPlayer) {
        if (isPlayer2Enabled) {
            TetrominoTypes.TetrominoType tetrominoType = TetrominoFactory.getRandomTetrominoType();

            Tetromino newPlayer1Tetromino = TetrominoFactory.createTetromino(tetrominoType, settingsModel.getFieldWidth());
            logger.debug("New Player1 Tetromino created: {}", newPlayer1Tetromino);
            player1.addNewTetromino(newPlayer1Tetromino);

            // create a New tetromino of the same type and add to Player2's Tetromino's Array.
            if (player2 != null) {
                Tetromino newPlayer2Tetromino = TetrominoFactory.createTetromino(tetrominoType, settingsModel.getFieldWidth());
                logger.debug("New Player2 Tetromino created: {}", newPlayer2Tetromino);
                player2.addNewTetromino(newPlayer2Tetromino);
            }
        } else {
            Tetromino newPlayer1Tetromino = TetrominoFactory.createRandomTetromino(settingsModel.getFieldWidth());
            logger.debug("New Player1 Tetromino created: {}", newPlayer1Tetromino);
            player1.addNewTetromino(newPlayer1Tetromino);
        }


    }

    public void createNewTetrominos(int number) {
        for (int i = 0; i < number; i++) {
            logger.debug("Creating Tetromino: {}", i);
            createNewTetromino(null);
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
                    if (aiManager != null) {
                        aiManager.shutdown();
                    }
                    stageController.changeScreenTo("MainMenu");
                    return true;
                }
            }
        } else {
            if (playerView.confirmQuitGame()) {
                logger.debug("Quiting Game.");
                player1.stopGameTime();
                if (aiManager != null) {
                    aiManager.shutdown();
                }
                stageController.changeScreenTo("MainMenu");
                return true;
            }
        }
        return false;
    }
    
    /**
     * Notify AI controller that a player has a new active piece ready for decisions.
     */
    public void onPlayerPieceSpawned(PlayerController playerController) {
        if (aiManager != null && playerController != null) {
            aiManager.onNewPiece(playerController);
        }
    }


    // AI Control Methods
    
    /**
     * Enable or disable AI control for the specified player.
     * @param playerNumber target player number
     * @param enabled true to enable, false to disable
     */
    public void setAIEnabled(int playerNumber, boolean enabled) {
        if (aiManager == null) {
            return;
        }
        aiManager.setEnabled(playerNumber, enabled);
        if (playerNumber == 1) {
            settingsModel.setPlayer1Type(enabled ? "AI" : "Human");
        } else if (playerNumber == 2) {
            settingsModel.setPlayer2Type(enabled ? "AI" : "Human");
        }
        logger.info("AI for player {} set to: {}", playerNumber, enabled ? "enabled" : "disabled");
    }

    /**
     * Convenience overload for player one AI control.
     */
    public void setAIEnabled(boolean enabled) {
        setAIEnabled(1, enabled);
    }

    /**
     * Check whether AI control is enabled for the specified player.
     * @param playerNumber target player number
     * @return true if AI is active
     */
    public boolean isAIEnabled(int playerNumber) {
        return aiManager != null && aiManager.isEnabled(playerNumber);
    }

    /**
     * Check whether AI is active for player one.
     * @return true if player one AI is active
     */
    public boolean isAIEnabled() {
        return isAIEnabled(1);
    }

    /**
     * Toggle AI control for the specified player.
     * @param playerNumber target player number
     */
    public void toggleAI(int playerNumber) {
        if (aiManager == null) {
            return;
        }
        boolean newState = !aiManager.isEnabled(playerNumber);
        setAIEnabled(playerNumber, newState);
    }

    /**
     * Convenience overload to toggle player one AI.
     */
    public void toggleAI() {
        toggleAI(1);
    }
    
    /**
     * Check if the game is currently paused
     * @return true if game is paused
     */
    public boolean isPaused() {
        return pause;
    }
}
