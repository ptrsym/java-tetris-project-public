package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class TShape implements TetrominoShapeProvider{
    public Image getImage() {
        return TetrominoTypes.TetrominoImage.T.getImage();
    }
    public Pane[][] getShape() {
        return new Pane[][]{
                {null, new Pane(), null}, // Row 0: empty, filled, empty
                {new Pane(), new Pane(), new Pane()}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "T-block";
    }
}
