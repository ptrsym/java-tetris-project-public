package org.pg33.model.tetromino;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TetrominoFactory {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(Tetromino.class);

    public static Tetromino createTetromino(TetrominoTypes.TetrominoType type, int fieldSize) {
        logger.debug("Creating Tetromino: {}", type);
        int startX = fieldSize / 2 - 1;
        TetrominoShapeProvider shapeProvider = ShapeFactory.getShapeProvider(type);
        logger.debug("Tetromino Shape: {}", (Object) shapeProvider.getShape());
        return new Tetromino(shapeProvider.getShape(), startX, 0, shapeProvider.getName(), shapeProvider.getImage());
    }

    public static Tetromino createRandomTetromino(int fieldSize) {
        logger.debug("Creating Random Tetromino.");
        TetrominoTypes.TetrominoType randomType = getRandomTetrominoType();
        return createTetromino(randomType, fieldSize);
    }

    public static TetrominoTypes.TetrominoType getRandomTetrominoType() {
        TetrominoTypes.TetrominoType[] types = TetrominoTypes.TetrominoType.values();
        return types[(int)(Math.random() * types.length)];
    }
}