package org.pg33.external;

import org.pg33.controller.ui.PlayerController;
import org.pg33.model.game.TetrisGameState;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerMonitor implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ServerMonitor.class);
    private final ServerConnectionControllor connectionControllor;
    private final MoveHandler controlHandler;
    private final GameState pureGameState;
    private TetrisGameState gameState;
    private volatile boolean running = true;
    private volatile boolean gameStarted = false;
    private final PlayerController playerController;


    public ServerMonitor(ServerConnectionControllor controller, MoveHandler handler, GameState pureGameState, PlayerController playerController, TetrisGameState gameState) {
        this.connectionControllor = controller;
        this.controlHandler = handler;
        this.pureGameState = pureGameState;
        this.playerController = playerController;
        this.gameState = gameState;
    }

    public void start() {
        Thread thread = new Thread(this);
        thread.start();
        logger.info("ServerMonitor thread started.");
    }

    public void stop() {
        running = false;
        logger.info("ServerMonitor thread stopped.");
    }

    @Override
    public void run() {
        while (running) {
            if (gameState.isPlaying() && pureGameState != null) {
                // Dynamically fetch the latest game state
                GameGrid grid = playerController.getGameGrid();
                Tetromino active = playerController.getActiveTetromino();
                Tetromino next = playerController.getGameState().getNextTetromino();

                if (grid != null && active != null && next != null) {
                    GameState gameStateProvider = new DefaultGameState(grid, active, next);
                    PureGame game = gameStateProvider.getGameState();

                    if (game != null) {
                        OpMove move = connectionControllor.requestMove(game);
                        if (move != null) {
                            if (!gameState.isExternalConnected()) {
                                // if the external player was Not connected previously, update the label to green, now that it's connected
                                playerController.updateExternalConnectionStatus(true);
                                gameState.setExternalConnected(true);
                            }
                            controlHandler.applyMove(move);
                        } else {
                            if (gameState.isExternalConnected()) {
                                // if the external player WAS connected previously, update the label to Red, now that it's disconnected
                                playerController.updateExternalConnectionStatus(false);
                                gameState.setExternalConnected(false);
                            }
                            logger.warn("No move received from server.");

                        }
                    } else {
                        logger.warn("pureGameState.getGameState() returned null.");
                    }
                } else {
                    if (gameState.isExternalConnected()) {
                        // if the external player WAS connected previously, update the label to Red, now that it's disconnected
                        playerController.updateExternalConnectionStatus(false);
                    }
                    logger.warn("Incomplete game state: grid={}, active={}, next={}", grid, active, next);
                }
            }

            try {
                Thread.sleep(1000); // Adjust interval as needed
            } catch (InterruptedException e) {
                logger.info("ServerMonitor thread interrupted.");
                break;
            }
        }

        logger.info("ServerMonitor thread exiting.");
    }
    public void setGameStarted(boolean started) {
        this.gameStarted = started;
    }
}
