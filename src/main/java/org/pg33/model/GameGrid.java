package org.pg33.model;


import static javafx.scene.layout.Priority.ALWAYS;

public class GameGrid extends BaseGrid {
    public GameGrid(int cols) {
        super();
        int rows = cols * 2;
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
