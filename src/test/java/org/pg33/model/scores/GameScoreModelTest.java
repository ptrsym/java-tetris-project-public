package org.pg33.model.scores;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameScoreModelTest {

    @Test
    void processScoreAppliesMultiplier() {
        GameScoreModel scoreModel = new GameScoreModel();

        scoreModel.processScore(100, 3);
        assertEquals(300, scoreModel.getScore(), "Score should increase by points multiplied by the multiplier");

        scoreModel.processScore(50, 2);
        assertEquals(400, scoreModel.getScore(), "Subsequent calls should accumulate on the current score");
    }
}
