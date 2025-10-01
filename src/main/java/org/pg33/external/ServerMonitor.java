package org.pg33.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerMonitor implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ServerMonitor.class);
    private final ServerConnectionControllor connectionControllor;
    private final MoveHandler controlHandler;
    private final GameState GameState;
    private volatile boolean running = true;
    private volatile boolean gameStarted = false;


    public ServerMonitor(ServerConnectionControllor controller, MoveHandler handler, GameState provider) {
        this.connectionControllor = controller;
        this.controlHandler = handler;
        this.GameState = provider;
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
                PureGame game = GameState.getGameState();
                if (game != null) {
                    OpMove move = connectionControllor.requestMove(game);
                    controlHandler.applyMove(move);
                } else {
                    logger.warn("GameState.getGameState() returned null.");
                }
            }
            try {
                Thread.sleep(1000); // Adjust interval as needed
            }
            catch (InterruptedException ignored) {

            }
        }
    }
    public void setGameStarted(boolean started) {
        this.gameStarted = started;
    }

}
