package org.pg33.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.pg33.util.ImportScenes;

import java.io.IOException;
import java.util.Map;

public class StageController {
    private Stage stage;
    private Map<String, Scene> scenes;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Scene getSceneByName(String name) {
        return this.scenes.get(name);
    }

    public void loadScenes() throws IOException {
        this.scenes = ImportScenes.getScenes();
    }

    public void changeSceneTo(String name) {
        Scene scene = getSceneByName(name);
        this.stage.setScene(scene);
    }

    public void showStage() {
        this.stage.show();
    }
}
