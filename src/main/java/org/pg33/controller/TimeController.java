package org.pg33.controller;

import javafx.animation.AnimationTimer;
import org.pg33.controller.ui.PlayerController;
import org.pg33.model.SettingsModel;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Controller responsible for time and automatic downward movement of Tetrominos in the Players current Game.
 */
public class TimeController extends AnimationTimer {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(TimeController.class);

    //Variables: Local
    private long ticks = 0;
    private long lastTick = 0;
    private final int startLevel;
    private double interval;
    private boolean paused = true;
    private int currentLevel;
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <p>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;


    //Variables: Object
    private final PlayerController playerController;


    //Constructors
    /**
     * Creates a TimeController for the given PlayerController.
     * @param playerController The PlayerController that this TimeController is associated with
     */
    public TimeController(PlayerController playerController) {
        this.playerController = playerController;
        this.startLevel = SettingsModel.getInstance().getLevel();
        this.playerLogger = LoggerFactory.getLogger("TimeController: " + playerController.getPlayerNo());
        playerLogger.debug("New TimeController Created: {}", this);
    }

    @Override
    public void handle(long now) {
        if (!paused) {
            ticks++;
            int cleared = playerController.getLinesCleared() / 10;
            currentLevel = startLevel + cleared;
            int newInterval = (200 - ((currentLevel * 10) / 2));
            // Clamp to minimum interval
            if (newInterval < 10) {
                newInterval = 10;
            }
            interval = newInterval;
            // Perform action if enough ticks have passed
            if ((ticks - lastTick) >= interval) {
                lastTick = ticks;
                drop();
            }
        }
    }

    private void drop() {
        playerLogger.debug("Dropping Tetromino");
        playerController.updateLevelLabel(String.valueOf(currentLevel));

        // Get active tetromino 
        Tetromino active = playerController.getActiveTetromino();
        
        // Check if piece can move down one step
        if (!playerController.checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            // NO collision - safe to move down
            active.moveDown();  // Update the tetromino's Y position
            playerController.updateActiveTetrominoOnGrid("down");  // Move the visual blocks
        } else {
            // Collision detected - piece can't move down anymore
            playerController.setTetrominoPosition();
        }
    }


    public void reset() {
        ticks = 0;
        lastTick = 0;
        interval = 0;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public boolean getPaused() { return paused; }
}
