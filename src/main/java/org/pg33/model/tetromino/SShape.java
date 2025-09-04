package org.pg33.model.tetromino;

public class SShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {0, 1, 1}, // Row 0: empty, filled, filled
                {1, 1, 0}  // Row 1: filled, filled, empty
        };
    }
    public String getName() {
        return "S-block";
    }
}
