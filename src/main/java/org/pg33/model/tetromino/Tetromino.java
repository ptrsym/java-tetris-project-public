package org.pg33.model.tetromino;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.pg33.model.SettingsModel;
import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Class represents a single Tetris Piece */
public class Tetromino extends Block {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(Tetromino.class);

    /** Fields in the class but outside of method private so that it can only be used in the tetromino class */

    private int[][] shape; // 2D array for the shape
    private List<Pane> shapePanes = new ArrayList<>();
    private int x;          // x position on the game board (left-right)
    private int y;          // y position on the game board (top-bottom)

    // contructor runs when a tetromino is created
    public Tetromino(int[][] shape, int x, int y, String name) {
        super(name);
        this.shape = shape;
        this.x = x;
        this.y = y;
    }
    // getters for each of the fields let the other parts of the code to read values
    public int[][] getShape() {
        return shape;
    }

    public int getRows() { return shape.length; }

    public int getCols() { return shape[0].length; }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public List<Integer> getPosition() {
        return List.of(x, y);
    }

    public void setShapePanes(List<Pane> shapePanes) {
        this.shapePanes = shapePanes;
    }

    public List<Pane> getShapePanes() {
        return this.shapePanes;
    }

    public void addShapePane(Pane pane) {
        this.shapePanes.add(pane);
    }

    public void resetShapePane() {
        this.shapePanes.clear();
    }

    public void removeShapePane(Pane pane) {
        this.shapePanes.remove(pane);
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
    public int[][] getNextRotation() { // define public method returns 2d array
        logger.debug("getting next rotation shape for: {}", Arrays.deepToString(shape)); // logger
        int rows = shape.length; // gets number of rows in current shape array
        int cols = shape[0].length; // gets number of columns in current shape array
        int[][] rotated = new int[cols][rows];  // creates new 2D array for rotated shape swapped cols and rows for first step in rotating
        for (int i = 0; i < rows; i++) {        // loops through each row of orignal shape
            for (int j = 0; j < cols; j++) {    // loops through each column of the orignal shape
                rotated[j][rows - 1 - i] = shape[i][j]; // takes value from orignal shape and places it in its new rotated position
            }
        }
        return rotated;
    }
    public void rotateClockwise() {
        logger.debug("Before Rotate shape clockwise: {}", Arrays.deepToString(shape));
        int rows = shape.length;
        int cols = shape[0].length;
        int[][] rotated = new int[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = shape[i][j];
            }
        }
        shape = rotated;
        logger.debug("After Rotate shape clockwise: {}", Arrays.deepToString(shape));

        int rightmostX = 0;
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] != 0) {
                    if (c > rightmostX) {
                        rightmostX = c;
                    }
                }
            }
        }
        int gridCols;
        gridCols = SettingsModel.getInstance().getFieldWidth();
        int rightEdge = x + rightmostX;
        int offGridBy = rightEdge - (gridCols - 1);
        if (offGridBy > 0) {
            x-=offGridBy;
        }

        int I = 0;
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] != 0) {
                    Pane blockPane = shapePanes.get(I);
                    GridPane.setColumnIndex(blockPane, x + c);
                    GridPane.setRowIndex(blockPane, y + r);
                    I++;
                }
            }
        }
    }

}


