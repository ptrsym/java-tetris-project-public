package org.pg33.model.game;

import org.pg33.model.SettingsModel;
import org.pg33.model.grid.GameGrid;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.tetromino.Tetromino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

/**
 * Model class that holds all the current game state data.
 * This includes tetrominos, score, lines cleared, game grid, and game status.
 */
public class TetrisGameState {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    static final Logger logger = LoggerFactory.getLogger(TetrisGameState.class);
    
    public enum GameStatus {
        NOT_STARTED,
        PLAYING,
        PAUSED,
        GAME_OVER
    }
    
    private ArrayList<Tetromino> tetrominos;
    private GameScoreModel gameScore;
    private int currentLevel;
    private int linesCleared;
    private GameGrid gameGrid;
    private GameStatus gameStatus;
    private String playerName;
    private String playerType;
    private int playerNo;
    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <br><br>
     * The Logger {@code logger}, is still used at the class level.
     */
    private Logger playerLogger;

    public TetrisGameState(int playerNo, String playerType) {
        this.tetrominos = new ArrayList<>();
        this.gameScore = new GameScoreModel();
        this.currentLevel = SettingsModel.getInstance().getLevel();
        this.linesCleared = 0;
        this.gameGrid = null;
        this.gameStatus = GameStatus.NOT_STARTED;
        this.playerName = "Player " + playerNo;
        this.playerNo = playerNo;
        this.playerType = playerType;
        this.playerLogger = LoggerFactory.getLogger("GameState: " + this.playerNo);
        playerLogger.debug("Created New GameState for Player {}: {}: {}", playerNo, playerType, this);
    }
    
    /**
     * Reset the game state to initial values
     */
    public void restartGame() {
        tetrominos = new ArrayList<>();
        gameScore = new GameScoreModel();
        currentLevel = SettingsModel.getInstance().getLevel();
        linesCleared = 0;
        gameGrid = null;
        gameStatus = GameStatus.NOT_STARTED;
        playerLogger.debug("Restarting GameState for Player {}: {}", playerNo, playerType);
    }


    // Getters and setters
    public TetrisGameState getGameState() {
        return this;
    }

    public GameScoreModel getGameScore() {
        return this.gameScore;
    }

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
    
    public int getCurrentScore() {
        return gameScore.getScore();
    }
    
    public String getCurrentScoreString() {
        return String.valueOf(gameScore.getScore());
    }
    
    public int getLinesCleared() {
        return linesCleared;
    }
    
    public void setLinesCleared(int linesCleared) {
        this.linesCleared = linesCleared;
    }

    public String getLinesClearedString() {
        return String.valueOf(linesCleared);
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


    public int getPlayerNo() {
        return playerNo;
    }

    public void setPlayerNo(int playerNo) {
        this.playerNo = playerNo;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public void addNewTetromino(Tetromino tetromino) {
        tetrominos.add(tetromino);
    }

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