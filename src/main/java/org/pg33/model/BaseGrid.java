package org.pg33.model;

import javafx.geometry.Pos;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;

import java.util.List;
import java.util.Objects;

abstract class BaseGrid extends GridPane {
    final GridPane grid;
    int cols = 0;
    int rows = 0;
    Priority hGrow = null;
    Priority vGrow = null;
    double cellPercentageSize = 0;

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
