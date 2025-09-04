package org.pg33.model.tetromino;

public class JShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{
                {0, 0, 1}, // Row 0: empty, empty, filled
                {1, 1, 1}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "J-block";
    }
}
