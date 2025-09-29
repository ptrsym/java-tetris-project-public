package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class JShape implements TetrominoShapeProvider{
    public Image getImage() {
        return TetrominoTypes.TetrominoImage.J.getImage();
    }
    public Pane[][] getShape() {
        return new Pane[][]{
                {null, null, new Pane()}, // Row 0: empty, filled, empty
                {new Pane(), new Pane(), new Pane()}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "J-block";
    }
}
