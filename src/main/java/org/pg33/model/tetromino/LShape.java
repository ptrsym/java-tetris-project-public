package org.pg33.model.tetromino;

public class LShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {1, 0, 0}, // Row 0: filled, empty, empty
                {1, 1, 1}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "L-block";
    }
}
