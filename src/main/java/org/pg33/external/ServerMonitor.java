package org.pg33.external;

import org.pg33.controller.ui.PlayerController;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerMonitor implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ServerMonitor.class);
    private final ServerConnectionControllor connectionControllor;
    private final MoveHandler controlHandler;
    private final GameState GameState;
    private volatile boolean running = true;
    private volatile boolean gameStarted = false;
    private final PlayerController playerController;


    public ServerMonitor(ServerConnectionControllor controller, MoveHandler handler, GameState gameState, PlayerController playerController) {
        this.connectionControllor = controller;
        this.controlHandler = handler;
        this.GameState = gameState;
        this.playerController = playerController;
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
            if (gameStarted && GameState != null) {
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
                            controlHandler.applyMove(move);
                        } else {
                            logger.warn("No move received from server.");
                        }
                    } else {
                        logger.warn("GameState.getGameState() returned null.");
                    }
                } else {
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
