package org.pg33;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class Tetris extends Application {
    static final Logger logger = LoggerFactory.getLogger(Tetris.class);

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        logger.info("Starting Tetris.");

// Stage can't be imported here the start function creates a stage or uses stage object Will need to try elsewhere
//        URL urlMainStage = Tetris.class.getClassLoader().getResource("JavaFX/scenes/MainWindow.fxml");
        URL urlGameScene = Tetris.class.getClassLoader().getResource("JavaFX/scenes/Game.fxml");
        URL urlLoadingScene = Tetris.class.getClassLoader().getResource("JavaFX/scenes/Loading.fxml");
        URL urlMainMenuScene = Tetris.class.getClassLoader().getResource("JavaFX/scenes/MainMenu.fxml");

        Scene sceneGame = FXMLLoader.load(urlGameScene);
        Scene sceneLoading = FXMLLoader.load(urlLoadingScene);
        Scene sceneMainMenu = FXMLLoader.load(urlMainMenuScene);

        primaryStage.setScene(sceneGame);
//        primaryStage.setScene(sceneLoading);
//        primaryStage.setScene(sceneMainMenu);
        primaryStage.setTitle("Tetris");
        primaryStage.show();
        HighScores testHighScores = new HighScores();
//        Uncomment to test adding a new highscore:
//        HighScore newHighScore = new HighScore("Test", 987654321);
//        testHighScores.add(newHighScore);
//        btn.setOnAction(e -> label.setText(testHighScores.toString()));

        logger.info("Started Tetris.");
    }
}

class Tetrominoe {
    protected String shape;
    protected int[][] grid = {{0, 0}, {0, 1}};
}

class HighScores {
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
            highScores.remove(10);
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
        logger.info("Loaded JSON Data: {}", jsonString);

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
        logger.info("High Scores sorted.");
        logger.debug("High Scores sorted: {}", highScores.toString());
    }

    @Override
    public String toString() {
        return highScores.stream().map(Object::toString).collect(Collectors.joining("\n"));
    }
}

class HighScore implements Comparable<HighScore> {
    private String name;
    private Long score;

    public HighScore(String name, long score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getScore() {
        return score;
    }

    public void setScore(Long score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return String.format("%1$-20s:%2$,20d", this.getName(), this.getScore());
    }

    @Override
    public int compareTo(HighScore other) {
        return Long.compare(this.score, other.score);
    }
}

class CheckFile {
    public static boolean exists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }
}