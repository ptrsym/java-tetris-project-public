package org.pg33.model;
/** Class represents a single Tetris Piece */
public class Tetromino {

    /** Fields in the class but outside of method private so that it can only be used in the tetromino class */

    private int[][] shape; // 2D array for the shape
    private int x;          // x position on the game board (left-right)
    private int y;          // y position on the game board (top-bottom)
    private String shapeName;   // shapeName of the Tetris piece

    // contructor runs when a tetromino is created
    public Tetromino(int[][] shape, int x, int y, String shapeName) {
        this.shape = shape;
        this.x = x;
        this.y = y;
        this.shapeName = shapeName;
    }
    // getters for each of the fields let the other parts of the code to read values
    public int[][] getShape() {
        return shape;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getShapeName() {
        return shapeName;
    }
    // setters for each of the fields let the other parts of the code to change values
    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }
    // Actions for the tetromino piece
    public void moveDown() {
        this.y = this.y + 1;     // Move the piece down by 1 row
    }
     public void moveLeft() {
        this.x = this.x - 1;     // Move the piece left by 1 column
    }
    
    public void moveRight() {
        this.x = this.x + 1;     // Move the piece right by 1 column
    }

    public void rotateClockwise()
    {
        int rows = shape.length;
        int cols = shape[0].length;
        int[][] rotated = new int[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = shape[i][j];
            }
        }
        shape = rotated;
    }

}


