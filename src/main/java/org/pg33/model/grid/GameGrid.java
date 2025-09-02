package org.pg33.model.grid;


import static javafx.scene.layout.Priority.ALWAYS;

public class GameGrid extends BaseGrid {
    public GameGrid(int cols, int rows) {
        super();
        if (rows != cols * 2) {
            // TODO: remove this once the fieldHeight settings correctly adjusts to the window size
            rows = cols * 2;
        }
        double percent = (double) 100 / cols;
        this.hGrow = ALWAYS;
        this.vGrow = ALWAYS;
        this.cols = cols;
        this.rows = rows;
        this.cellPercentageSize = percent;
        this.grid.setGridLinesVisible(true);
        this.applyRows();
        this.applyCols();
    }
}
