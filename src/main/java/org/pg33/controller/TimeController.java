package org.pg33.controller;

import javafx.animation.AnimationTimer;
import org.pg33.controller.ui.PlayerController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.pg33.model.game.TetrisGameState.GameStatus.PLAYING;

/**
 * Controller responsible for time and automatic downward movement of Tetrominos in the Players current Game.
 */
public class TimeController extends AnimationTimer {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(TimeController.class);

    //Variables: Local
    private long ticks = 0;
    private double interval;
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <p>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;


    //Variables: Object
    /**
     * The instance of the PlayerController class used to coordinate the Player Class elements.
     */
    private final PlayerController playerController;


    //Constructors
    /**
     * Creates a TimeController for the given PlayerController.
     * @param playerController The PlayerController that this TimeController is associated with
     * @param startLevel The start level for the Players Game
     */
    public TimeController(PlayerController playerController, int startLevel) {
        this.playerController = playerController;
        updateInterval(startLevel);
        this.playerLogger = LoggerFactory.getLogger("TimeController: " + this.playerController.getPlayerNo());
        playerLogger.debug("New TimeController Created: {}", this);
    }

    @Override
    public void handle(long now) {
        if (playerController.getGameStatus() == PLAYING) {
            // If player is External and not connected, don't auto-drop
            if ("External".equalsIgnoreCase(playerController.getPlayerType()) 
                && !playerController.getGameState().isExternalConnected()) {
                return;
            }
            
            ticks++;

            // Perform action if enough ticks have passed
            if (ticks >= interval) {
                logger.debug("Dropping on Interval: {}", interval);
                playerController.moveDown();
                ticks = 0;
            }
        }
    }

    public void resetTicks() {
        ticks = 0;
    }

    /**
     * Updates the interval at which the Active Tetromino moves down a row
     * @param level The current level of the Game
     */
    public void updateInterval(int level) {
        int newInterval = (200 - ((level * 10) / 2));
        // Clamp to minimum interval
        if (newInterval < 20) {
            newInterval = 20;
        }
        this.interval = newInterval;
    }
}
