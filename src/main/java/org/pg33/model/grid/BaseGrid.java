package org.pg33.model.grid;

import javafx.geometry.Pos;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;

// Refactored to change to interface to allow for more flexible implementation. Each time the 
// grid is created, a new instance of the implementing class will be used, allowing for different
// configurations and behaviors.



abstract class BaseGrid implements GridContainer {
    protected final GridPane grid;
    protected int cols = 0;
    protected int rows = 0;
    protected Priority hGrow = null;
    protected Priority vGrow = null;
    protected double cellPercentageSize = 0;

    public BaseGrid() {
        this.grid = new GridPane();
        this.grid.getStyleClass().add("grid-background");
        this.grid.setAlignment(Pos.CENTER);
    }

    void applyCols() {
        for (int i = 0; i < cols; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(cellPercentageSize);
            col.setHgrow(hGrow);
            grid.getColumnConstraints().add(col);
        }
    }

    void applyRows() {
        for (int i = 0; i < rows; i++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(cellPercentageSize);
            row.setVgrow(vGrow);
            grid.getRowConstraints().add(row);
        }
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
}
