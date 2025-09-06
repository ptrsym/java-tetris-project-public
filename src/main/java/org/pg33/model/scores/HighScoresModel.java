package org.pg33.model.scores;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.pg33.util.CheckFile;
import org.pg33.view.SettingsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

public class HighScoresModel {
    /**
     * The Logger for this class.
     * <br><br>
     * The Logger uses org.slf4j.LoggerFactory and logback.xml to enable the class to log events using the Class,
     * and Method name where the logger is used.<br><br>
     * Usage: {@code logger.{LogLevel}("String to send to log.");}<br>
     * Usage: {@code logger.{LogLevel}("String to send to log with expanded variable: {}.", variableName);}<br><br>
     * Example: {@code logger.debug("Stage Controller Loaded: {}", this.stageController);}<br>
     */
    private static final Logger logger = LoggerFactory.getLogger(HighScoresModel.class);

    protected ArrayList<HighScore> highScores = new ArrayList<>();

    public HighScoresModel() throws NoSuchFieldException, IllegalAccessException {
        try {
            this.loadHighScores();
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateHighScores() {
    }

    public void addHighScore(String name, Integer score) {
        HighScore newScore = new HighScore(name, score);
        newHighScore(newScore);
    }

    public void newHighScore(HighScore highScore) {
        /*
            Adds a new High Score Object to the High Scores ArrayList
            Sorts and removes the lowest scores to keep 10 High Scores
            Updates HighScores
         */
        this.highScores.add(highScore);
        logger.info("New High Score Added: {}", highScore.toString());

        sort();
        while ((long) highScores.size() > (long) 10) {
            logger.debug("HighScores Count Before: {}", highScores.size());
            highScores.remove(10);
            logger.debug("HighScores Count After: {}", highScores.size());
            logger.debug("Removed lowest HighScore: {}", highScores.toString());
        }

        updateHighScores();
    }

    public void loadHighScores() throws URISyntaxException, IOException {
        /*
          Loads the High Scores data from a file in the same directory as the .jar,
          or from a resource file in the .jar, both named "Tetris-HighScores.json"
         */
        Gson gson = new Gson();

        String path = System.getProperty("user.dir");
        String saveFile = "Tetris-HighScores.json";
        String filePath = path + "/" + saveFile;

        String jsonString;
        if (CheckFile.exists(filePath)) {
            logger.info("{} save file exists", saveFile);
            jsonString = Files.readString(Paths.get(filePath));
        } else {
            logger.info("{} save file does not exist, falling back to resource file instead.", saveFile);
            jsonString = Files.readString(Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource(saveFile)).toURI()));
        }
        logger.debug("Loaded JSON Data: {}", jsonString);

        Type listType = new TypeToken<ArrayList<HighScore>>() {
        }.getType();
        highScores = gson.fromJson(jsonString, listType);
        this.sort();
    }

    public void saveHighScores() throws URISyntaxException, IOException {
        /*
          Saves the High Scores data to a file in the same directory as the .jar, named "Tetris-HighScores.json"
         */
        Gson gson = new Gson();

        String path = System.getProperty("user.dir");
        String saveFile = "Tetris-HighScores.json";

        try (FileWriter outFile = new FileWriter(saveFile, false)) {
            gson.toJson(highScores, outFile);
            logger.debug("Saved JSON Data to: {}", path + saveFile);
        }
    }

    public void sort() {
        /*
            Sorts the High Scores ArrayList High Score Objects based on highest score
         */
        this.highScores.sort(Collections.reverseOrder());
        logger.debug("High Scores sorted: {}", highScores);
    }

    public ArrayList<Integer> getScores() {
        ArrayList<Integer> scores = new ArrayList<>();
        for (HighScore highScore : highScores) {
            scores.add(highScore.score());
        }
        return scores;
    }

    public Boolean checkHighScore(Integer score) {
        for (Integer highscore : getScores()) {
            if (score >= highscore) {
                return true;
            }
        }
        return false;
    }

    public int getHighScorePosition(String name) {
        for (int i = 0; i < highScores.size(); i++) {
            if (highScores.get(i).name().equals(name)) {
                return i + 1; // return the index +1 to show the position of the High Score
            }
        }
        return -1; // If not found return -1
    }

    public ArrayList<HighScore> getHighScores() {
        return highScores;
    }

    @Override
    public String toString() {
        return highScores.stream().map(Object::toString).collect(Collectors.joining("\n"));
    }
}
