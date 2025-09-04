package org.pg33.model.tetromino;

public class ShapeFactory {
    public static TetrominoShapeProvider getShapeProvider(TetrominoTypes.TetrominoType type) {
        switch (type) {
            case I -> {
                return new IShape();
            }
            case T -> {
                return new TShape();
            }
            case S -> {
                return new SShape();
            }
            case Z -> {
                return new ZShape();
            }
            case L -> {
                return new LShape();
            }
            case J -> {
                return new JShape();
            }
            case O -> {
                return new OShape();
            }
            default -> throw new IllegalArgumentException("Unknown Tetromino type: " + type);
        }
    }
}
