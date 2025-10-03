package org.pg33.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileUtilTest {

    @Test
    void loadFromJsonFileFallsBackToResourceWhenSaveMissing() {
        String fileName = "Tetris-HighScores.json";

        if (CheckFile.exists(fileName)) {
            FileUtil.removeJsonFile(fileName);
        }
        assertFalse(CheckFile.exists(fileName), fileName + " does not exist.");

        String json = FileUtil.loadFromJsonFile(fileName);
        System.out.println("Test: " + json);
        assertNotNull(json, "Fallback loader should return content when the save file is absent");
        assertFalse(json.isBlank(), "Loaded JSON should contain scoreboard data");
        assertTrue(json.contains("\"Batman\""), "Default high score table should be loaded from resources");
    }
}
