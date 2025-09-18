package org.pg33.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheckFileTest {

    @Test
    void testExists() {
        assertTrue(CheckFile.exists("src/main/resources/Tetris-HighScores.json"));
    }

    @Test
    void testNotExists() {
        assertFalse(CheckFile.exists("src/main/resources/not-real.file"));
    }
}