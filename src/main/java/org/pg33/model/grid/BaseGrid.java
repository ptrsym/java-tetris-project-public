package org.pg33.model.grid;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Stack;

// Refactored to change to interface to allow for more flexible implementation. Each time the 
// grid is created, a new instance of the implementing class will be used, allowing for different
// configurations and behaviors.



abstract class BaseGrid implements GridContainer {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(BaseGrid.class);

    protected final GridPane grid;
    protected StackPane gridFrame;
    protected Scene scene;
    protected int cols = 0;
    protected int rows = 0;
    protected Priority hGrow = Priority.NEVER;
    protected Priority vGrow = Priority.NEVER;
    protected double colPercent = 0;
    protected double rowPercent = 0;
    protected double cellSize = 30;


    public BaseGrid() {
        this.grid = new GridPane();
        this.grid.getStyleClass().add("grid-background");
        this.grid.setAlignment(Pos.CENTER);
        this.gridFrame = (StackPane) grid.getParent();
        this.scene = grid.getScene();
    }

    void addCols() {
//        logger.debug("Cols: {}", cols);
        for (int i = 0; i < cols; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setHgrow(hGrow);
            col.setMinWidth(cellSize);
            col.setMaxWidth(cellSize);
            col.setPrefWidth(cellSize);
            grid.getColumnConstraints().add(col);
        }
    }

    void addRows() {
//        logger.debug("Rows: {}", rows);
        for (int i = 0; i < rows; i++) {
            RowConstraints row = new RowConstraints();
            row.setVgrow(vGrow);
            row.setMinHeight(cellSize);
            row.setMaxHeight(cellSize);
            row.setPrefHeight(cellSize);
            grid.getRowConstraints().add(row);
        }
    }

    public void updateGridSize() {
        Bounds parentBounds = grid.getBoundsInParent();
//        double sceneHeight = scene.getHeight();
        double gridHeight = cellSize * rows;
        double gridWidth = cellSize * cols;
        grid.setMinHeight(gridHeight);
        grid.setMinWidth(gridWidth);
        grid.layout();
    }

    public int getRows() {
        return this.rows;
    }

    public int getCols() {
        return this.cols;
    }

    public GridPane getGrid() {
        return grid;
    }

    public String toString() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add("Height: ".concat(String.valueOf(grid.getHeight())));
        strings.add("Width: ".concat(String.valueOf(grid.getWidth())));
        return strings.toString();
    }
}
