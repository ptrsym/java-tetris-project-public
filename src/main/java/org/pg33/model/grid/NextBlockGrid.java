package org.pg33.model.grid;


import org.pg33.model.tetromino.Tetromino;
import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static javafx.scene.layout.Priority.NEVER;

public class NextBlockGrid extends BaseGrid {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(NextBlockGrid.class);

    public NextBlockGrid(Tetromino tetromino) {
        super();
        this.hGrow = NEVER;
        this.vGrow = NEVER;
        this.cols = tetromino.getCols();
        this.rows = tetromino.getRows();
        this.cellPercentageSize = 16.66666666666667;
        this.applyRows();
        this.applyCols();
        this.showTetrominoOnGrid(tetromino);
    }

    private void showTetrominoOnGrid(Tetromino tetromino) {

        // Get the shape and position of the current Tetromino
        int[][] shape = tetromino.getShape();

        // Render the Tetromino on the grid idk if this will work honestly??!
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != 0) {                         // Non-zero indicates a block / check if block exists
                    this.grid.add(tetromino.getBlock(), col, row);
                }
            }
        }
    }
}
