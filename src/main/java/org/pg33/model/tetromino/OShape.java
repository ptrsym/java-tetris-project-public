package org.pg33.model.tetromino;

public class OShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {1, 1}, // Row 0: filled, filled
                {1, 1}  // Row 1: filled, filled
        };
    }
    public String getName() {
        return "O-block";
    }
}
