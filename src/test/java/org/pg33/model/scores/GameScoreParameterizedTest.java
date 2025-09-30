package org.pg33.model.scores;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Parameterized Tests Demonstration")
class GameScoreParameterizedTest {

    @ParameterizedTest(name = "Score {0} * multiplier {1} should equal {2}")
    @CsvSource({
        "100, 1, 100",
        "100, 2, 200",
        "100, 3, 300",
        "50, 5, 250",
        "200, 4, 800"
    })
    @DisplayName("Parameterized - Score calculation with CSV data")
    void testParameterized_ScoreCalculationWithCsv(int baseScore, int multiplier, int expectedTotal) {
        GameScoreModel model = new GameScoreModel();
        model.processScore(baseScore, multiplier);
        assertEquals(expectedTotal, model.getScore());
    }

    @ParameterizedTest(name = "Multiplier {0} should work correctly")
    @ValueSource(ints = {1, 2, 3, 5, 10})
    @DisplayName("Parameterized - Different multipliers")
    void testParameterized_DifferentMultipliers(int multiplier) {
        GameScoreModel model = new GameScoreModel();
        int baseScore = 100;
        model.processScore(baseScore, multiplier);
        assertEquals(baseScore * multiplier, model.getScore());
    }

    @ParameterizedTest(name = "Test case: {0}")
    @MethodSource("provideScoreTestCases")
    @DisplayName("Parameterized - Complex test cases from method")
    void testParameterized_ComplexScenarios(ScoreTestCase testCase) {
        GameScoreModel model = new GameScoreModel();
        
        for (ScoreOperation op : testCase.operations) {
            model.processScore(op.baseScore, op.multiplier);
        }
        
        assertEquals(testCase.expectedFinalScore, model.getScore());
    }

    static Stream<ScoreTestCase> provideScoreTestCases() {
        return Stream.of(
            new ScoreTestCase(
                "Single operation",
                new ScoreOperation[]{new ScoreOperation(100, 2)},
                200
            ),
            new ScoreTestCase(
                "Multiple operations",
                new ScoreOperation[]{
                    new ScoreOperation(100, 1),
                    new ScoreOperation(50, 2)
                },
                200
            ),
            new ScoreTestCase(
                "Complex scoring",
                new ScoreOperation[]{
                    new ScoreOperation(100, 3),
                    new ScoreOperation(200, 2),
                    new ScoreOperation(50, 1)
                },
                750
            )
        );
    }

    static class ScoreTestCase {
        String description;
        ScoreOperation[] operations;
        int expectedFinalScore;

        ScoreTestCase(String description, ScoreOperation[] operations, int expectedFinalScore) {
            this.description = description;
            this.operations = operations;
            this.expectedFinalScore = expectedFinalScore;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    static class ScoreOperation {
        int baseScore;
        int multiplier;

        ScoreOperation(int baseScore, int multiplier) {
            this.baseScore = baseScore;
            this.multiplier = multiplier;
        }
    }
}
