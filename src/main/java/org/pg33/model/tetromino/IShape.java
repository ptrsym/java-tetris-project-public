package org.pg33.model.tetromino;

public class IShape implements TetrominoShapeProvider{
    public int[][] getShape() {
        return new int[][]{{1, 1, 1, 1}};
    }
    public String getName() {
        return "I-block";
    }
}
