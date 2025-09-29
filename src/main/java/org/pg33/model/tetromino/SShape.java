package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class SShape implements TetrominoShapeProvider{
    public Image getImage() {
        return TetrominoTypes.TetrominoImage.S.getImage();
    }
    public Pane[][] getShape() {
        return new Pane[][]{
                {null, new Pane(), new Pane()}, // Row 0: empty, filled, empty
                {new Pane(), new Pane(), null}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "S-block";
    }
}
