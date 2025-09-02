package org.pg33.model.grid;

import javafx.scene.layout.GridPane;

public interface GridContainer {
    int getRows();
    int getCols();
    GridPane getGrid();
}