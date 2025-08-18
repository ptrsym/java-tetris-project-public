package org.pg33.util;

import org.pg33.model.Tetromino; // import tetromino object

public class TetrominoFactory {
    // static method to call method without creating a tetromino factory object
    public static Tetromino createIPiece(Integer x) {
        int[][] shape = {
            {1, 1, 1, 1}
        };
        return new Tetromino(shape, x, 0, "I-block"); // create a I piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createTPiece(Integer x) {
        int[][] shape = {
            {0, 1, 0}, // Row 0: empty, filled, empty
            {1, 1, 1}  // Row 1: filled, filled, filled
        };
        return new Tetromino(shape, x, 0, "T-block"); // create a T piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createSPiece(Integer x) {
        int[][] shape = {
            {0, 1, 1}, // Row 0: empty, filled, filled
            {1, 1, 0}  // Row 1: filled, filled, empty
        };
        return new Tetromino(shape, x, 0, "S-block"); // create a S piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createZPiece(Integer x) {
        int[][] shape = {
            {1, 1, 0}, // Row 0: filled, filled, empty
            {0, 1, 1}  // Row 1: empty, filled, filled
        };
        return new Tetromino(shape, x, 0, "Z-block"); // create a Z piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createLPiece(Integer x) {
        int[][] shape = {
            {1, 0, 0}, // Row 0: filled, empty, empty
            {1, 1, 1}  // Row 1: filled, filled, filled
        };
        return new Tetromino(shape, x, 0, "L-block"); // create a L piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createJPiece(Integer x) {
        int[][] shape = {
            {0, 0, 1}, // Row 0: empty, empty, filled
            {1, 1, 1}  // Row 1: filled, filled, filled
        };
        return new Tetromino(shape, x, 0, "J-block"); // create a J piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    public static Tetromino createOPiece(Integer x) {
        int[][] shape = {
            {1, 1}, // Row 0: filled, filled
            {1, 1}  // Row 1: filled, filled
        };
        return new Tetromino(shape, x, 0, "O-block"); // create a O piece roughly in the center will need to change x value to middle of grid size when we get there.
    }
    // method to create random tetromino
    public static Tetromino createRandomTetromino(Integer fieldSize) {
        Integer startX = fieldSize / 2 - 1;
        int random = (int) (Math.random() * 7); // generate a random number between 0 and 6
        switch (random) {
            case 0:
                return createIPiece(startX);
            case 1:
                return createTPiece(startX);
            case 2:
                return createSPiece(startX);
            case 3:
                return createZPiece(startX);
            case 4:
                return createLPiece(startX);
            case 5:
                return createJPiece(startX);
            case 6:
                return createOPiece(startX);
            default:
                return createOPiece(startX);
        }
    }
}