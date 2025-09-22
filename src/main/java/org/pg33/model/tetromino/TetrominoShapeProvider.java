package org.pg33.model.tetromino;

import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public interface TetrominoShapeProvider {
    Image getImage();
    Pane[][] getShape();
    String getName();
}
