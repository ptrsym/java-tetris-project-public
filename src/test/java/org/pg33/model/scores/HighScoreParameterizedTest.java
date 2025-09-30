package org.pg33.model.scores;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Demonstrates PARAMETERIZED TESTS using JUnit Jupiter's @ParameterizedTest.
 * This allows running the same test with different input values.
 */
class HighScoreParameterizedTest {

    /**
     * Example 1: Using @ValueSource for simple value sets
     * Tests that high scores can be created with various valid score values
     */
    @ParameterizedTest
    @ValueSource(ints = {100, 500, 1000, 5000, 10000})
    @DisplayName("Should create HighScore with various valid score values")
    void shouldCreateHighScoreWithValidScores(int score) {
        HighScore highScore = new HighScore("TestPlayer", score, "Human");
        
        assertEquals(score, highScore.score(), "Score should match the input value");
        assertEquals("TestPlayer", highScore.name(), "Name should be TestPlayer");
        assertEquals("Human", highScore.type(), "Type should be Human");
    }

    /**
     * Example 2: Using @CsvSource for multiple parameters per test
     * Tests the HighScore comparison logic with different score combinations
     */
    @ParameterizedTest
    @CsvSource({
        "1000, 500,   1",     // First score higher
        "500,  1000, -1",     // Second score higher
        "1000, 1000,  0",     // Equal scores
        "100,  99,    1",     // Small difference (first higher)
        "50,   100,  -1"      // Small difference (second higher)
    })
    @DisplayName("Should correctly compare HighScore objects")
    void shouldCompareHighScoresCorrectly(int score1, int score2, int expectedResult) {
        HighScore highScore1 = new HighScore("Player1", score1, "AI");
        HighScore highScore2 = new HighScore("Player2", score2, "AI");
        
        int comparisonResult = highScore1.compareTo(highScore2);
        
        if (expectedResult > 0) {
            assertTrue(comparisonResult > 0, 
                "Score " + score1 + " should be greater than " + score2);
        } else if (expectedResult < 0) {
            assertTrue(comparisonResult < 0, 
                "Score " + score1 + " should be less than " + score2);
        } else {
            assertEquals(0, comparisonResult, 
                "Scores " + score1 + " and " + score2 + " should be equal");
        }
    }

    /**
     * Example 3: Using @MethodSource for complex argument sets
     * Tests different player types and name combinations
     */
    @ParameterizedTest
    @MethodSource("provideHighScoreTestData")
    @DisplayName("Should create HighScore with various player types and names")
    void shouldHandleDifferentPlayerTypesAndNames(String name, int score, String type, boolean isValid) {
        if (isValid) {
            HighScore highScore = new HighScore(name, score, type);
            
            assertEquals(name, highScore.name(), "Name should match");
            assertEquals(score, highScore.score(), "Score should match");
            assertEquals(type, highScore.type(), "Type should match");
            assertNotNull(highScore.toString(), "toString should not be null");
        } else {
            // For invalid cases, we just verify we can create the object
            // (The current implementation doesn't validate inputs, but this demonstrates the pattern)
            assertDoesNotThrow(() -> new HighScore(name, score, type));
        }
    }

    /**
     * Provider method for complex test data
     * Returns a stream of Arguments containing: name, score, type, isValid
     */
    private static Stream<Arguments> provideHighScoreTestData() {
        return Stream.of(
            Arguments.of("Alice", 1000, "Human", true),
            Arguments.of("Bob", 2000, "AI", true),
            Arguments.of("Charlie", 500, "External", true),
            Arguments.of("Diana", 15000, "Human", true),
            Arguments.of("Eve", 0, "AI", true),
            Arguments.of("", 100, "Human", true),  // Empty name - still valid in current implementation
            Arguments.of("Player123", 999999, "AI", true)
        );
    }

    /**
     * Example 4: Testing the toString format with multiple score values
     */
    @ParameterizedTest
    @CsvSource({
        "Player1, 1000",
        "Player2, 10000",
        "Player3, 100",
        "Player4, 999999"
    })
    @DisplayName("Should format toString correctly for various scores")
    void shouldFormatToStringCorrectly(String name, int score) {
        HighScore highScore = new HighScore(name, score, "Human");
        String result = highScore.toString();
        
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains(name), "toString should contain player name");
        // The format is "name:formatted_score", so it should contain a colon
        assertTrue(result.contains(":"), "toString should contain colon separator");
    }
}
