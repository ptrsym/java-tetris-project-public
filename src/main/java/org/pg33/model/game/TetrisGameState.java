package org.pg33.model.game;

import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.tetromino.Tetromino;

import java.util.ArrayList;

/**
 * Model class that holds all the current game state data.
 * This includes tetrominos, score, lines cleared, game grid, and game status.
 */
public class TetrisGameState {
    
    public enum GameStatus {
        NOT_STARTED,
        PLAYING,
        PAUSED,
        GAME_OVER
    }
    
    private ArrayList<Tetromino> tetrominos;
    private GameScoreModel currentScore;
    private Integer currentLevel;
    private Integer linesCleared;
    private GameGrid gameGrid;
    private GameStatus gameStatus;
    private String playerName;
    private String playerType;

    public TetrisGameState() {
        reset();
    }
    
    /**
     * Reset the game state to initial values
     */
    public void reset() {
        tetrominos = new ArrayList<>();
        currentScore = new GameScoreModel();
        linesCleared = 0;
        gameGrid = null;
        gameStatus = GameStatus.NOT_STARTED;
        playerName = "";
    }
    
    // Getters and setters
    public ArrayList<Tetromino> getTetrominos() {
        return tetrominos;
    }
    
    public void setTetrominos(ArrayList<Tetromino> tetrominos) {
        this.tetrominos = tetrominos;
    }
    
    public Tetromino getActiveTetromino() {
        return tetrominos.isEmpty() ? null : tetrominos.getFirst();
    }
    
    public Tetromino getNextTetromino() {
        return tetrominos.size() < 2 ? null : tetrominos.get(1);
    }
    
    public GameScoreModel getCurrentScore() {
        return currentScore;
    }
    
    public void setCurrentScore(GameScoreModel currentScore) {
        this.currentScore = currentScore;
    }
    
    public int getScoreValue() {
        return currentScore.getScore();
    }
    
    public Integer getLinesCleared() {
        return linesCleared;
    }
    
    public void setLinesCleared(Integer linesCleared) {
        this.linesCleared = linesCleared;
    }
    
    public String getLinesClearedString() {
        return linesCleared.toString();
    }
    
    public void addLinesCleared(int lines) {
        this.linesCleared += lines;
    }
    
    public GameGrid getGameGrid() {
        return gameGrid;
    }
    
    public void setGameGrid(GameGrid gameGrid) {
        this.gameGrid = gameGrid;
    }
    
    public GameStatus getGameStatus() {
        return gameStatus;
    }
    
    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerType() { return playerType; }

    public void setPlayerType(String playerType) { this.playerType = playerType; }

    public boolean isPlaying() {
        return gameStatus == GameStatus.PLAYING;
    }
    
    public boolean isPaused() {
        return gameStatus == GameStatus.PAUSED;
    }
    
    public boolean isGameOver() {
        return gameStatus == GameStatus.GAME_OVER;
    }



}