package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.pg33.model.SettingsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Class represents a single Tetris Piece */
public class Tetromino extends Block {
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

    /** Fields in the class but outside of method private so that it can only be used in the tetromino class */

    private List<Pane> shapePanes = new ArrayList<>();
    private int x;          // x position on the game board (left-right)
    private int y;          // y position on the game board (top-bottom)

    // contructor runs when a tetromino is created
    public Tetromino(Pane[][] shape, int x, int y, String name, Image image) {
        super(name, shape);
        logger.debug("Constructing Tetromino: Name: {}, Shape: {}", name, shape);
        this.x = x;
        this.y = y;
        this.image = image;
        this.addBlockPanes();
    }
    // getters for each of the fields let the other parts of the code to read values
    public Pane[][] getShape() {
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

//    public void setShapePanes(List<Pane> shapePanes) {
//        this.shapePanes = shapePanes;
//    }

    public List<Pane> getShapePanes() {
        return this.shapePanes;
    }

//    public void addShapePane(Pane pane) {
//        this.shapePanes.add(pane);
//    }
//
//    public void resetShapePane() {
//        this.shapePanes.clear();
//    }
//
//    public void removeShapePane(Pane pane) {
//        this.shapePanes.remove(pane);
//    }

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

    public Pane[][] getNextRotation() { // define public method returns 2d array
        logger.debug("getting next rotation shape for: {}", Arrays.deepToString(shape)); // logger
        int rows = shape.length; // gets number of rows in current shape array
        int cols = shape[0].length; // gets number of columns in current shape array
        Pane[][] rotated = new Pane[cols][rows];  // creates new 2D array for rotated shape swapped cols and rows for first step in rotating
        for (int i = 0; i < rows; i++) {        // loops through each row of orignal shape
            for (int j = 0; j < cols; j++) {    // loops through each column of the orignal shape
                rotated[j][rows - 1 - i] = shape[i][j]; // takes value from orignal shape and places it in its new rotated position
            }
        }
        return rotated;
    }
    public void rotateClockwise() {
        logger.debug("Before Rotate shape clockwise: {}", Arrays.deepToString(shape));
        shape = getNextRotation();
        logger.debug("After Rotate shape clockwise: {}", Arrays.deepToString(shape));

        int rightmostX = 0;
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] != null) {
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
                if (shape[r][c] != null) {
                    Pane blockPane = shapePanes.get(I);
                    GridPane.setColumnIndex(blockPane, x + c);
                    GridPane.setRowIndex(blockPane, y + r);
                    I++;
                }
            }
        }
    }

    private void addBlockPanes() {
        logger.debug("Adding Block Images to Tetromino: Shape: {}", (Object) this.shape);
        // Add each block of the Tetromino to the correct Grid cell to match the Tetromino shape
        for (int row = 0; row < shape.length; row++) {              // loops each row of the tromino shape
            logger.debug("Block Shape Row {}: {}", row, this.shape);
            for (int col = 0; col < shape[row].length; col++) {     // loops each column of the tetromino shape
                logger.debug("BlockShape Row: {}, Col: {}, {}", row, col, shape[row][col]);
                if (shape[row][col] != null) {                         // Non-zero indicates a block / check if block exists
                    createBlock(shape[row][col]);
                    shapePanes.add(shape[row][col]);
                }
            }
        }
        logger.debug("Block Shape: {}", (Object) shape);
        logger.debug("Shape Panes: {}", shapePanes);
    }

}


