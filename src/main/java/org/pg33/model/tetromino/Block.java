package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;

abstract class Block {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(Block.class);

    private String shapeName;
    Pane[][] shape; // 2D array for the shape
    Image image;

    public Block(String shapeName, Pane[][] shape) {
        this.shapeName = shapeName;
        this.shape = shape;
        logger.trace("Constructing Tetromino: Name: {}, Shape: {}", this.shapeName, this.shape);
    }

    public void setShapeName(String shapeName) {
        this.shapeName = shapeName;
    }

    public String getShapeName() { return shapeName; }

    public void createBlock(Pane pane) {
        logger.debug("Creating new Block.");
        // Create a Pane and the loaded image bound to the panes dimensions
        ImageView image = new ImageView(this.image);
        pane.prefWidthProperty().bind(pane.heightProperty());
        pane.getChildren().add(image);
        image.fitHeightProperty().bind(pane.heightProperty());
        image.fitWidthProperty().bind(pane.widthProperty());
    }

    public Pane getBlock(int col, int row) {
        logger.debug("Returning Block: Row: {}, Col: {}", row, col);
        logger.debug("From Shape: {}", (Object) shape);
        // Returns the block at the given coordinates
        return shape[row][col];
    }
}
