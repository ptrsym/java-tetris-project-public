package org.pg33.controller;

import javafx.animation.AnimationTimer;
import org.pg33.model.SettingsModel;
import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.SettingsView;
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
    private int level;
    private double interval = 120;
    private double dropStep = 10;
    private int rampRate = 1800;
    private boolean paused = true;
    private GameController game;

    public TimeController(GameController game) {
        this.game = game;
        this.level = SettingsModel.getInstance().getLevel();
        setLevel();
    }

    @Override
    public void handle(long now) {
        if (!paused) {
            ticks++;
        }

        int steps = (int) (ticks / rampRate);
        double newInterval = 120 - steps * dropStep;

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

    private void drop() {
        System.out.println("move " + ticks);
        System.out.println("Current drop interval: " + interval + " " + level +  " " + rampRate);

        game.cLevel(interval);

        // Get active tetromino 
        Tetromino active = game.getActiveTetromino();
        
        // Check if piece can move down one step
        if (!game.checkCollision(active.getX(), active.getY() + 1, active.getShape())) {
            // NO collision - safe to move down
            System.out.println(active.getX() + " " + active.getY() + " " + active.getShape());
            active.moveDown();  // Update the tetromino's Y position
            game.updateActiveTetrominoOnGrid("down");  // Move the visual blocks
        } else {
            // Collision detected - piece can't move down anymore
            game.clearFullRows(game.getGameGrid());
            System.out.println("Piece hit bottom or other piece - spawning new one");
            game.newActiveTetromino();
        }
        System.out.println("Current drop interval: " + interval);

    }

    public void setLevel() {
        rampRate = switch (level) {
            case 1 -> 1800;
            case 2 -> 1620;
            case 3 -> 1440;
            case 4 -> 1260;
            case 5 -> 1080;
            case 6 -> 900;
            case 7 -> 720;
            case 8 -> 540;
            case 9 -> 360;
            case 10 -> 180;
            default -> 1860;
        };
    }

    public void reset() {
        ticks = 0;
        lastTick = 0;
        interval = 120;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public boolean getPaused() { return paused; }
}
