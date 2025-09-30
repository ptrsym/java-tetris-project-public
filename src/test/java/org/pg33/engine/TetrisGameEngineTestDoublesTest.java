package org.pg33.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pg33.model.scores.GameScoreModel;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Stub Test Double Demonstration")
class TetrisGameEngineTestDoublesTest {

    private GameScoreModelStub scoreStub;

    @BeforeEach
    void setUp() {
        scoreStub = new GameScoreModelStub();
    }

    @Test
    @DisplayName("Stub - GameScoreModel always returns fixed score")
    void testStub_AlwaysReturnsFixedScore() {
        assertEquals(9999, scoreStub.getScore());
        
        scoreStub.processScore(100, 1);
        assertEquals(9999, scoreStub.getScore());
        
        scoreStub.processScore(500, 3);
        assertEquals(9999, scoreStub.getScore());
    }

    @Test
    @DisplayName("Stub - Always returns fixed score string")
    void testStub_ReturnsFixedScoreString() {
        assertEquals("9999", scoreStub.getScoreString());
        assertEquals("9999", scoreStub.getScoreString());
    }

    @Test
    @DisplayName("Stub - processScore does nothing")
    void testStub_ProcessScoreDoesNothing() {
        assertEquals(9999, scoreStub.getScore());
        
        scoreStub.processScore(1000, 5);
        scoreStub.processScore(2000, 10);
        scoreStub.processScore(5000, 1);
        
        assertEquals(9999, scoreStub.getScore());
    }

    private static class GameScoreModelStub extends GameScoreModel {
        
        @Override
        public int getScore() {
            return 9999;
        }

        @Override
        public String getScoreString() {
            return "9999";
        }

        @Override
        public void processScore(int baseScore, int multiplier) {
        }
    }
}
