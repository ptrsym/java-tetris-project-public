package org.pg33.ai;

import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;

/**
 * Utility to build a board occupancy matrix (rows x cols) excluding the active tetromino blocks.
 * Cells: 0 empty, 1 occupied (locked blocks).
 */
public class BoardStateExtractor {
    public static int[][] extract(GameGrid gameGrid, Tetromino active) {
        int rows = gameGrid.getRows();
        int cols = gameGrid.getCols();
        int[][] board = new int[rows][cols];
        GridPane grid = gameGrid.getGrid();

        for (Node node : grid.getChildren()) {
            if (active != null && active.getShapePanes().contains(node)) {
                // Skip active piece blocks (AI environment inserts piece separately)
                continue;
            }
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r != null && c != null && r >= 0 && r < rows && c >= 0 && c < cols) {
                board[r][c] = 1;
            }
        }
        return board;
    }
}
