package org.pg33.model.tetromino;

public class TetrominoFactory {
    public static Tetromino createTetromino(TetrominoTypes.TetrominoType type, int x) {
        TetrominoShapeProvider shapeProvider = ShapeFactory.getShapeProvider(type);
        return new Tetromino(shapeProvider.getShape(), x, 0, shapeProvider.getName());
    }

    public static Tetromino createRandomTetromino(int fieldSize) {
        int startX = fieldSize / 2 - 1;
        TetrominoTypes.TetrominoType[] types = TetrominoTypes.TetrominoType.values();
        TetrominoTypes.TetrominoType randomType = types[(int)(Math.random() * types.length)];
        return createTetromino(randomType, startX);
    }
}