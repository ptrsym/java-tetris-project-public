package org.pg33.model.tetromino;

public class TShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {0, 1, 0}, // Row 0: empty, filled, empty
                {1, 1, 1}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "T-block";
    }
}
