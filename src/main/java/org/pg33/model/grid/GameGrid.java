package org.pg33.model.grid;


public class GameGrid extends BaseGrid {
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
