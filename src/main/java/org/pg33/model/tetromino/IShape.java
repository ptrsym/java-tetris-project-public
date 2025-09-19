package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class IShape implements TetrominoShapeProvider{
    public Image getImage() {
        return TetrominoTypes.TetrominoImage.I.getImage();
    }
    public Pane[][] getShape() {
        return new Pane[][]{
                {new Pane(), new Pane(), new Pane(), new Pane()}, // Row 0: empty, filled, empty
        };
    }
    public String getName() {
        return "I-block";
    }
}
