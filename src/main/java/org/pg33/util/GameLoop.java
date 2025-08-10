package org.pg33.util;

import javafx.animation.AnimationTimer;

public class GameLoop extends AnimationTimer {
    private long StartTime = -1;
    private long lastActionTime = -1;
    private double currentInterval = 2.0;
    private int difficulty = 1;

    @Override
    public void handle(long now) {
        if (StartTime == -1) {
            StartTime = now;
            lastActionTime = now;
        }

        double elapsedTime = (now - StartTime) / 1_000_000_000.0;
        double timeSinceLastAction = (now - lastActionTime) / 1_000_000_000.0;
        double intervalDrop = 0.2;

        int dropPeriod = switch (difficulty) {
            case 3 -> 10;
            case 2 -> 20;
            case 1 -> 30;
            default -> 31;
        };

        int drops = (int) (elapsedTime / dropPeriod);
        double newInterval = 2.0 - drops * intervalDrop;

        if (newInterval < 0.3) {
            newInterval = 0.3;
        }

        currentInterval = newInterval;

        // Perform action if enough time has passed
        if (timeSinceLastAction >= currentInterval) {
            lastActionTime = now;
            //block.move() ();
        }

    }

    public void setDifficulty(int level) {
        this.difficulty = level;
    }
}