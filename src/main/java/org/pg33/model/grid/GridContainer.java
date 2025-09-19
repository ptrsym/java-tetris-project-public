package org.pg33.model.grid;

import javafx.scene.layout.GridPane;

/**
 * Interface implementing Grid Methods
 */
public interface GridContainer {
    //TODO: Can possibly be removed now that InputCommandHandler is an interface.
    int getRows();
    int getCols();
    GridPane getGrid();
}