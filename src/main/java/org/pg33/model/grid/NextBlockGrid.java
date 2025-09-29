package org.pg33.model.grid;


import javafx.scene.layout.Pane;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class to create a new NextBlockGrid used to show the Next Block for the Player Game.
 * <p>
 * This Grid is placed inside the NextGridFrame JavaFX StackPane Element on the Players Game Screen. It contains the
 * Next Tetromino to be added to the Players Game.
 */
public class NextBlockGrid extends BaseGrid {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(NextBlockGrid.class);

    /**
     * Creates a new NextBlockGrid for the Player with the Next Tetromino added to it.
     * <p>
     * The number of columns and rows is set to be the same as the Given Tetromino's so that it can be centred in the
     * Next Block Frame.
     * @param tetromino The Tetromino to add to the NextBlockGrid
     */
    public NextBlockGrid(Tetromino tetromino) {
        super();
        this.cols = tetromino.getCols();
        this.rows = tetromino.getRows();
        this.colPercent = 16.66666666666667;
        this.rowPercent = 16.66666666666667;
        this.cellSize = 25;
        this.addRows();
        this.addCols();
        this.addTetrominoToGrid(tetromino);
    }

    /**
     * Adds the given Tetromino to this NextBlockGrid.
     * @param tetromino The Tetromino to add to the NextBlockGrid
     */
    private void addTetrominoToGrid(Tetromino tetromino) {
        Pane[][] shape = tetromino.getShape();
        // Add each block of the Tetromino to the correct Grid cell to match the Tetromino shape
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                if (shape[row][col] != null) {                         // Non-zero indicates a block / check if block exists
                    this.grid.add(tetromino.getBlock(col, row), col, row);
                }
            }
        }
    }
}
