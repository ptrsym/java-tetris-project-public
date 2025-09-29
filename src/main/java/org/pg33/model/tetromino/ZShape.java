package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class ZShape implements TetrominoShapeProvider{
    public Image getImage() {
        return TetrominoTypes.TetrominoImage.Z.getImage();
    }
    public Pane[][] getShape() {
        return new Pane[][]{
                {new Pane(), new Pane(), null}, // Row 0: empty, filled, empty
                {null, new Pane(), new Pane()}  // Row 1: filled, filled, filled
        };
    }
    public String getName() {
        return "Z-block";
    }
}
