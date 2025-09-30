package org.pg33.model.scores;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.pg33.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;

/**
 * This Class holds the current High Scores for the game, and load, add or update them.
 */
public class HighScoresModel {
    /**
     * The Logger for this class.
     * <p>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<p>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<p>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(HighScoresModel.class);

    /**
     * Creates an Instance of itself and is the only Instance in the application
     */
    private static final HighScoresModel instance = new HighScoresModel();
    /**
     * The ArrayList that hold the Top ten High Scores in the game.
     */
    protected ArrayList<HighScore> highScores = new ArrayList<>();

    /**
     * Constructor will load the High Scores either from the default values, or from an external json file, if present.
     */
    private HighScoresModel() {
        loadHighScores();
    }

    /**
     * This method returns the instance of this class to allow other classes to access the data within it.
     *
     * @return This class Instance
     */
    public static HighScoresModel getInstance() {
        return instance;
    }

    /**
     * This Method is used to add new high scores to the High Score table.
     * <p>
     * After a new HighScore has been added to the ArrayList, it is sorted, then the lowest score is removed. Only 10
     * High Scores are kept.
     *
     * @param name  The name of the player that achieved the High Score
     * @param score The score the player achieved
     * @param type The Player Type of the player that achieved the High Score
     * @return The Integer of the position of the newly created High Score
     */
    public int addHighScore(String name, Integer score, String type) {
        HighScore newScore = new HighScore(name, score, type);

        this.highScores.add(newScore);
        logger.info("New High Score Added: {}", newScore);

        this.sort();
        while ((long) highScores.size() > (long) 10) {
            logger.debug("HighScores Count Before: {}", highScores.size());
            highScores.remove(10);
            logger.debug("HighScores Count After: {}", highScores.size());
            logger.debug("Removed lowest HighScore: {}", highScores.toString());
        }
        return highScores.indexOf(newScore) + 1;
    }

    /**
     * This Method is used to load the High Score from the Tetris-HighScores.json file and sort them.
     * <p>
     * The Tetris-HighScores.json can either be the internal resource file, or a file saved in the same directory as this Application.
     * After loading the JSON String it will use gson to create the ArrayList of HighScore entries used for the High Scores Screen.
     */
    public void loadHighScores() {
        Gson gson = new Gson();

        String jsonString = FileUtil.loadFromJsonFile("Tetris-HighScores.json");

        Type listType = new TypeToken<ArrayList<HighScore>>() {
        }.getType();
        highScores = gson.fromJson(jsonString, listType);
        this.sort();
    }

    /**
     * This Method is used to save the High Scores to a JSON file located in the save directory as the Application.
     */
    public void saveHighScores() {
        FileUtil.saveToJson(highScores, "Tetris-HighScores.json");
    }

    /**
     * This Method sorts the HighScore entries in the Arraylist by the score value Highest first.
     */
    private void sort() {
        /*
            Sorts the High Scores ArrayList High Score Objects based on highest score
         */
        this.highScores.sort(Collections.reverseOrder());
        logger.debug("High Scores sorted: {}", highScores);
    }

    /**
     * This Method returns an ArrayList with only the score values.
     *
     * @return ArrayList of Score values as Integers
     */
    private ArrayList<Integer> getScores() {
        ArrayList<Integer> scores = new ArrayList<>();
        for (HighScore highScore : highScores) {
            scores.add(highScore.score());
        }
        return scores;
    }

    /**
     * This Method is used to Check if the given score is higher than any existing score.
     *
     * @param score The Score to compare against existing score values
     * @return True if score is greater than any existing value
     */
    public Boolean checkHighScore(Integer score) {
        for (Integer highScore : getScores()) {
            if (score > highScore) {
                return true;
            }
        }
        return false;
    }

    /**
     * This Method returns the Top Ten High Scores as and ArrayList of HighScore entries.
     *
     * @return ArrayList of HighScore entries as the Top Ten High Scores
     */
    public ArrayList<HighScore> getHighScores() {
        return highScores;
    }

    /**
     * This Method resets the active High Scores file using the default resource file.
     */
    public void resetHighScores() {
        String jsonString = FileUtil.loadFromJsonFile("Default/Tetris-HighScores.json");
        Gson gson = new Gson();
        Type listType = new TypeToken<ArrayList<HighScore>>() {}.getType();
        ArrayList<HighScore> defaultScores = gson.fromJson(jsonString, listType);
        FileUtil.saveToJson(defaultScores, "Tetris-HighScores.json");
        loadHighScores();
        logger.info("High Scores reset from resource file.");
    }
}
