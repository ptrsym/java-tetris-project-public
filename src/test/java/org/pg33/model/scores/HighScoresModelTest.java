package org.pg33.model.scores;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HighScoresModelTest {

    private HighScoresModel model;
    private ArrayList<HighScore> snapshot;

    @BeforeEach
    void setUp() {
        model = HighScoresModel.getInstance();
        snapshot = new ArrayList<>(model.getHighScores());
        model.getHighScores().clear();
    }

    @AfterEach
    void tearDown() {
        model.getHighScores().clear();
        model.getHighScores().addAll(snapshot);
    }

    @Test
    void addHighScoreMaintainsTopTenAndOrder() {
        for (int i = 0; i < 10; i++) {
            model.highScores.add(new HighScore("Player" + i, 1000 - (i * 50), "AI"));
        }

        int position = model.addHighScore("Champion", 5000, "Human");

        assertEquals(1, position, "New highest score should return first position");
        assertEquals(10, model.getHighScores().size(), "High score table should retain only ten entries");
        assertEquals("Champion", model.getHighScores().getFirst().name(), "Highest score should be at the top of the table");

        List<HighScore> scores = model.getHighScores();
        for (int i = 1; i < scores.size(); i++) {
            assertTrue(scores.get(i - 1).score() >= scores.get(i).score(), "High scores should remain sorted in descending order");
        }
    }

    @Test
    void checkHighScoreDetectsNewHigh() {
        model.highScores.addAll(List.of(
                new HighScore("Alpha", 1200, "AI"),
                new HighScore("Bravo", 900, "AI"),
                new HighScore("Charlie", 600, "AI")
        ));

        assertTrue(model.checkHighScore(950), "Score higher than existing entries should be recognised as a new high score");
        assertFalse(model.checkHighScore(100), "Score lower than all entries should not be considered a new high score");
    }
}
