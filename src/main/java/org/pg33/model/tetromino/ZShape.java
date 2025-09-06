package org.pg33.model.tetromino;

public class ZShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {1, 1, 0}, // Row 0: filled, filled, empty
                {0, 1, 1}  // Row 1: empty, filled, filled
        };
    }
    public String getName() {
        return "Z-block";
    }
}
