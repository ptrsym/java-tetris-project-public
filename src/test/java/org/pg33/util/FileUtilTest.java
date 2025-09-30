package org.pg33.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileUtilTest {

    @Test
    void loadFromJsonFileFallsBackToResourceWhenSaveMissing() {
        String json = FileUtil.loadFromJsonFile("Default/Tetris-HighScores.json");

        assertNotNull(json, "Fallback loader should return content when the save file is absent");
        assertFalse(json.isBlank(), "Loaded JSON should contain scoreboard data");
        assertTrue(json.contains("\"Batman\""), "Default high score table should be loaded from resources");
    }
}
