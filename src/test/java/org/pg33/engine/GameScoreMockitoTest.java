package org.pg33.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pg33.model.scores.GameScoreModel;
import org.pg33.model.SettingsModel;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito Framework Demonstration")
class GameScoreMockitoTest {

    @Mock
    private SettingsModel mockSettings;

    private GameScoreModel scoreModel;

    @BeforeEach
    void setUp() {
        scoreModel = new GameScoreModel(0, mockSettings);
    }

    @Test
    @DisplayName("Mock - Verify processScore calculates correctly")
    void testMock_ProcessScoreCalculation() {
        scoreModel.processScore(100, 1);
        assertEquals(100, scoreModel.getScore());
        
        scoreModel.processScore(50, 2);
        assertEquals(200, scoreModel.getScore());
    }

    @Test
    @DisplayName("Mock - Verify multiple score processing calls")
    void testMock_MultipleScoreProcessing() {
        scoreModel.processScore(100, 3);
        scoreModel.processScore(200, 2);
        
        assertEquals(700, scoreModel.getScore());
    }

    @Test
    @DisplayName("Mock - Settings model is injected correctly")
    void testMock_SettingsModelInjected() {
        assertNotNull(mockSettings);
    }

    @Test
    @DisplayName("Mock - Score string conversion works")
    void testMock_ScoreStringConversion() {
        scoreModel.setScore(5000);
        assertEquals("5000", scoreModel.getScoreString());
        
        scoreModel.setScore(12345);
        assertEquals("12345", scoreModel.getScoreString());
    }

    @Test
    @DisplayName("Mock - Score resets correctly")
    void testMock_ScoreReset() {
        scoreModel.processScore(1000, 5);
        assertEquals(5000, scoreModel.getScore());
        
        scoreModel.setScore(0);
        assertEquals(0, scoreModel.getScore());
    }
}
