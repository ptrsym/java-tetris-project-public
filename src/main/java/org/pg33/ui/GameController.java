package org.pg33.ui;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;

public class GameController extends ConfigurationController
{
    //FXML access to scene components
    @FXML private Scene gameScene;  //FIXME: Probably don't need this as you shouldn't modify the scene from the root
    @FXML private GridPane gameGrid;
    //private Tetrimino Block = new Tetrimino(); TODO: Add block functionality

    //Member Variables: Logic
    public void initGame()
    {
        //Config game
        reconfigureGridPane();

        //TODO: Spawn first block

        //TODO: Spawn preview block

        //TODO: Begin clock
        processTick();
    }

    public void reconfigureGridPane(){
        //Begin reconfigure of rows/cols by clearing old
        gameGrid.getColumnConstraints().clear();
        gameGrid.getRowConstraints().clear();

        //Init new rows/cols
        int numCols =  10;   //config.getWidth();    TODO: Have configurationController object initialised in main for access here
        int numRows =  20;   //config.getHeight();   TODO: Have configurationController object initialised in main for access here

        //Apply new grid config
        for (int i = 0; i < numCols; i++)
        {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / numCols);
            gameGrid.getColumnConstraints().add(col);
        }
        for (int i = 0; i < numRows; i++)
        {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / numRows);
            gameGrid.getRowConstraints().add(row);
        }
    }

    public void processTick()
    {
        //TODO: Add gameState processing
    }
}
