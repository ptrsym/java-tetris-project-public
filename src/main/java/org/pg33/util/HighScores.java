package org.pg33.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.pg33.model.HighScore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

public class HighScores {
    /*
        Implement as a "Bill Pugh Singleton" Design pattern
     */
    private static final Logger logger = LoggerFactory.getLogger(HighScores.class);
    private ArrayList<HighScore> highScores = new ArrayList<>();

    public HighScores() {
        try {
            this.loadHighScores();
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
        logger.info("HighScores Loaded.");
    }

    public void add(HighScore highScore) {
        /*
            Adds a new High Score Object to the High Scores ArrayList
            then sorts and removes the lowest scores to keep 10 High Scores
         */
        this.highScores.add(highScore);
        logger.info("New High Score Added: {}", highScore.toString());

        this.sort();
        while ((long) highScores.size() > (long) 10) {
            logger.debug("HighScores Count Before: {}", highScores.size());
            highScores.remove(10);
            logger.debug("HighScores Count After: {}", highScores.size());
            logger.debug("Removed lowest HighScore: {}", highScores.toString());
        }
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

    public void sort() {
        /*
            Sorts the High Scores ArrayList High Score Objects based on highest score
         */
        this.highScores.sort(Collections.reverseOrder());
        logger.debug("High Scores sorted: {}", highScores);
    }

    @Override
    public String toString() {
        return highScores.stream().map(Object::toString).collect(Collectors.joining("\n"));
    }
}
