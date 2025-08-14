package org.pg33.util;

import javafx.animation.AnimationTimer;
import org.pg33.model.Settings;
import org.pg33.ui.GameController;

public class GameLoop extends AnimationTimer {
    private long ticks = 0;
    private long lastTick = 0;
    private int level;
    private double interval = 120;
    private double dropStep = 12;
    private int rampRate = 1800;
    private boolean paused = true;
    private GameController game;
    private int score = 0;

    public GameLoop(GameController game) {
        this.game = game;
        this.level = Settings.getInstance().getLevel();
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
        if (newInterval < 9) {
            newInterval = 9;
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
        game.updateActiveTetrominoOnGrid("down");
        System.out.println("Current drop interval: " + interval + " " + level +  " " + rampRate);
        game.score(ticks,
                level,
                rampRate);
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
