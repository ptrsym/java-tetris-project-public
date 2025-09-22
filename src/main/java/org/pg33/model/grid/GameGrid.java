package org.pg33.model.grid;

import org.pg33.engine.TetrisGameEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class to create the GameGrid used for the Player Game.
 * <p>
 * This Grid is placed inside the GameGridFrame JavaFX StackPane Element on the Players Game Screen. It contains the
 * Active Tetromino controlled by the Player, and all others blocks in play.
 */
public class GameGrid extends BaseGrid {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(GameGrid.class);


    /**
     * Creates a new GameGrid for the Player with the number of columns and rows given.
     * @param cols How many columns wide the GameGrid is
     * @param rows How many rows high the GameGrid is
     */
    public GameGrid(int cols, int rows) {
        super();
        this.colPercent = (double) 100 / cols;
        this.rowPercent = (double) 100 / rows;
        this.cols = cols;
        this.rows = rows;
        this.grid.setGridLinesVisible(true);
        this.addRows();
        this.addCols();
    }
}
