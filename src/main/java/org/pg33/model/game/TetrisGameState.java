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
    private static final Logger logger = LoggerFactory.getLogger(TetrisGameState.class);

    /**
     * Enum for the Game Statuses.
     */
    public enum GameStatus {
        /**
         * GameStatus Enum indicating the Game has not started.
         */
        NOT_STARTED,
        /**
         * GameStatus Enum indicating the Game is currently playing.
         */
        PLAYING,
        /**
         * GameStatus Enum indicating the Game is currently paused.
         */
        PAUSED,
        /**
         * GameStatus Enum indicating the Game has finished
         */
        GAME_OVER
    }


    //Variables: Local
    /**
     * Holds the Tetrominos for the players current Game.
     * <br><br>
     * Tetrominos are created in the GameController, then added to this ArrayList. This ensures 2 Player Games receive
     * the same sequence of Tetrominos.
     */
    private ArrayList<Tetromino> tetrominos;
    private int currentLevel;
    private int linesCleared;
    private String playerName;
    private String playerType;
    private int playerNo;


    //Variables: Object
    private GameScoreModel gameScore;
    private GameGrid gameGrid;
    private GameStatus gameStatus;

    /**
     * Local Logger to print the Player Number in logs to distinguish errors between players.
     * <br><br>
     * The Logger {@code logger}, is still used at the class level.
     */
    private final Logger playerLogger;


    //Constructors
    /**
     * Creates a TetrisGameState to store all data related to the Players current Game.
     * @param playerNo Number used to identify the player
     * @param playerType The PlayerType {@code Human}, {@code AI}, {@code External}
     */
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


    //Methods
    //Methods: Setters
    public void setLinesCleared(int linesCleared) {
        this.linesCleared = linesCleared;
    }

    /**
     * @param gameGrid The {@code GameGrid} to add
     * @see TetrisGameState#getGameGrid()
     */
    public void setGameGrid(GameGrid gameGrid) {
        this.gameGrid = gameGrid;
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public void setPlayerType(String playerType) { this.playerType = playerType; }

    public void setPlayerNo(int playerNo) {
        this.playerNo = playerNo;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }


    //Methods: Getters
    /**
     * Returns this TetrisGameState for other Classes to utilise if needed.
     * @return The {@code TetrisGameState} for the Players current Game
     */
    public TetrisGameState getGameState() {
        return this;
    }
    /**
     * Returns the GameScoreModel used for scoring in the Players current Game.
     * @return The {@code GameScoreModel} for the Players current Game
     */
    public GameScoreModel getGameScore() {
        return this.gameScore;
    }
    /**
     * Returns the Tetrominos ArrayList for the Players current Game.
     * @return The {@code ArrayList<Tetromino>} containing the Tetrominos for the Players current Game.
     */
    public ArrayList<Tetromino> getTetrominos() {
        return tetrominos;
    }
    /**
     * Returns the Active tetromino to be displayed
     * @return The Active {@code Tetromino} for the Players current Game.
     */
    public Tetromino getActiveTetromino() {
        return tetrominos.isEmpty() ? null : tetrominos.getFirst();
    }

    /**
     * Returns the next tetromino to be displayed
     * @return The Next {@code Tetromino} for the Players current Game.
     */
    public Tetromino getNextTetromino() {
        return tetrominos.size() < 2 ? null : tetrominos.get(1);
    }

    /**
     * Get the size of the Tetrominos ArrayList from the Players GameState
     * @return The size of the ArrayList as an {@code int}
     */
    public int getTetrominosSize() {
        playerLogger.trace("Getting the size of Tetrominos ArrayList.");
        return tetrominos.size();
    }

    /**
     * Returns the current score for the Players current Game.
     * @return The current score for the Players current Game as an {@code int}.
     */
    public int getCurrentScore() {
        return gameScore.getScore();
    }

    /**
     * Returns the current score for the Players current Game.
     * @return The current score for the Players current Game as a {@code String}.
     */
    public String getCurrentScoreString() {
        return String.valueOf(gameScore.getScore());
    }

    /**
     * Returns the number of Lines that have been cleared for the Players current Game.
     * @return The of Lines that have been cleared for the Players current Game as an {@code int}.
     */
    public int getLinesCleared() {
        return linesCleared;
    }

    /**
     * Returns the number of Lines that have been cleared for the Players current Game.
     * @return The of Lines that have been cleared for the Players current Game as a {@code String}.
     */
    public String getLinesClearedString() {
        return String.valueOf(linesCleared);
    }

    /**
     * Returns the player's GameGrid which contains all blocks in play.
     *
     * @return
     * The {@code GameGrid} for the Players current game
     * @see TetrisGameState#setGameGrid(GameGrid)
     */
    public GameGrid getGameGrid() {
        return gameGrid;
    }

    /**
     * Returns the Players Game's current play Status.
     * @return The {@code GameStatus Enum} of the Players current Game
     */
    public GameStatus getGameStatus() {
        return gameStatus;
    }

    /**
     * Returns the current Player's Name.
     * @return The Name of the current Player as a {@code String}.
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Returns the current Player's player Type.
     * @return The Player Type of the current Player as a {@code String}.
     */
    public String getPlayerType() { return playerType; }


    /**
     * Returns the current Player's player number.
     * @return The number of the current Player as an {@code int}.
     */
    public int getPlayerNo() {
        return playerNo;
    }

    /**
     * Returns the current level for the Players current Game.
     * @return The current level of the Game as an {@code int}.
     */
    public Integer getCurrentLevel() {
        return currentLevel;
    }


    //Methods: Logic
    /**
     * Reset the game state to initial values.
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

    /**
     * Increments the linesCleared by the given {@code int}.
     * @param lines
     * The number of lines cleared from the GameGrid
     */
    public void addLinesCleared(int lines) {
        playerLogger.trace("Adding cleared lines: {}", lines);
        this.linesCleared += lines;
    }

    /**
     * Adds the given {@code Tetromino} to the Tetrominos Arraylist
     * @param tetromino
     * The Tetromino to add to the ArrayList
     * {@link TetrisGameState#tetrominos}
     */
    public void addNewTetromino(Tetromino tetromino) {
        tetrominos.add(tetromino);
    }

    /**
     * Removes the Active Tetromino from the Tetrominos ArrayList
     */
    public void removeActiveTetromino() {
        playerLogger.trace("Active Tetromino Removed.");
        tetrominos.removeFirst();
    }

    /**
     * Checks if the Tetromino's Array has enough Tetromino's to cycle a new Tetromino onto the GameGrid, and Update the Next Block.
     * @return
     * {@code true} if the ArrayList contains 2 or less Tetrominos
     * {@code false} if the ArrayList contains more than 2 Tetrominos.
     */
    public boolean isCreateTetrominoRequired() {
        playerLogger.trace("Checking if a new Tetromino needs to be created.");
        return tetrominos.size() <= 2;
    }

    /**
     * Returns boolean whether the players current GameStatus is {@code PLAYING}.
     * @return
     * {@code true} if the players current GameStatus is {@code PLAYING}
     * {@code false} if the players current GameStatus is NOT {@code PLAYING}
     */
    public boolean isPlaying() {
        return gameStatus == GameStatus.PLAYING;
    }

    /**
     * Returns boolean whether the players current GameStatus is {@code PAUSED}.
     * @return
     * {@code true} if the players current GameStatus is {@code PAUSED}
     * {@code false} if the players current GameStatus is NOT {@code PAUSED}
     */
    public boolean isPaused() {
        return gameStatus == GameStatus.PAUSED;
    }

    /**
     * Returns boolean whether the players current GameStatus is {@code GAME_OVER}.
     * @return
     * {@code true} if the players current GameStatus is {@code GAME_OVER}
     * {@code false} if the players current GameStatus is NOT {@code GAME_OVER}
     */
    public boolean isGameOver() {
        return gameStatus == GameStatus.GAME_OVER;
    }
}