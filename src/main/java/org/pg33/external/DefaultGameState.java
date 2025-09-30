package org.pg33.external;

import javafx.scene.layout.Pane;
import org.pg33.ai.BoardStateExtractor;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.tetromino.Tetromino;

public class DefaultGameState implements GameState {
    private final GameGrid gameGrid;
    private final Tetromino activeTetromino;
    private final Tetromino nextTetromino;

    public DefaultGameState(GameGrid gameGrid, Tetromino activeTetromino, Tetromino nextTetromino) {
        this.gameGrid = gameGrid;
        this.activeTetromino = activeTetromino;
        this.nextTetromino = nextTetromino;
    }

    @Override
    public PureGame getGameState() {
        PureGame game = new PureGame();

        game.setWidth(gameGrid.getCols());
        game.setHeight(gameGrid.getRows());
        game.setCells(BoardStateExtractor.extract(gameGrid, activeTetromino));
        game.setCurrentShape(convertShapeToMatrix(activeTetromino.getShape()));
        game.setNextShape(convertShapeToMatrix(nextTetromino.getShape()));

        return game;
    }

    private int[][] convertShapeToMatrix(Pane[][] shape) {
        int rows = shape.length;
        int cols = shape[0].length;
        int[][] matrix = new int[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                matrix[r][c] = (shape[r][c] != null) ? 1 : 0;
            }
        }

        return matrix;
    }
}

