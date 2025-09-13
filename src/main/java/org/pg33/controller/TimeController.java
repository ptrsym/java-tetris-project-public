package org.pg33.controller;

import javafx.animation.AnimationTimer;
import org.pg33.model.SettingsModel;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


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

    private long ticks = 0;
    private long lastTick = 0;
    private final int level;
    private double interval;
    private boolean paused = true;
    private int cleared;
    private final GameController gameController;

    public TimeController(GameController gameController) {
        this.gameController = gameController;
        this.level = SettingsModel.getInstance().getLevel();
    }

    @Override
    public void handle(long now) {
        if (!paused) {
            ticks++;
            cleared = gameController.getLinesCleared();


            double newInterval = 180 - (cleared / 10) * 10 * level;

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
        System.out.println("Current drop interval: " + interval + " " + level  + " " + cleared);

        gameController.cLevel(interval);

        // Get active tetromino 
        Tetromino active = gameController.getActiveTetromino();
        
        // Check if piece can move down one step
        if (!gameController.checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            // NO collision - safe to move down
            active.moveDown();  // Update the tetromino's Y position
            gameController.updateActiveTetrominoOnGrid("down");  // Move the visual blocks
        } else {
            // Collision detected - piece can't move down anymore
            gameController.setTetrominoPosition();
        }
    }


    public void reset() {
        ticks = 0;
        lastTick = 0;
        interval = 180;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public boolean getPaused() { return paused; }
}
