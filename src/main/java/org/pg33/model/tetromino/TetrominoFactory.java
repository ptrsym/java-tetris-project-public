package org.pg33.model.tetromino;

public class TetrominoFactory {
    public static Tetromino createTetromino(TetrominoTypes.TetrominoType type, int fieldSize) {
        int startX = fieldSize / 2 - 1;
        TetrominoShapeProvider shapeProvider = ShapeFactory.getShapeProvider(type);
        return new Tetromino(shapeProvider.getShape(), startX, 0, shapeProvider.getName());
    }

    public static Tetromino createRandomTetromino(int fieldSize) {
//        int startX = fieldSize / 2 - 1;
//        TetrominoTypes.TetrominoType[] types = TetrominoTypes.TetrominoType.values();
//        TetrominoTypes.TetrominoType randomType = types[(int)(Math.random() * types.length)];
        TetrominoTypes.TetrominoType randomType = getRandomTetrominoType();
        return createTetromino(randomType, fieldSize);
    }

    public static TetrominoTypes.TetrominoType getRandomTetrominoType() {
        TetrominoTypes.TetrominoType[] types = TetrominoTypes.TetrominoType.values();
        return types[(int)(Math.random() * types.length)];
    }
}