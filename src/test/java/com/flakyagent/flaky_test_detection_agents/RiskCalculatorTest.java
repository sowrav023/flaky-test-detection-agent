
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiskScoreCalculatorTest {

    private final RiskScoreCalculator calculator =
            new RiskScoreCalculator();

    @Test
    void shouldReturnLowRiskForStableTest() {

        FailurePattern pattern = new FailurePattern(
                10, 10, 0, 0, 0, 0, 0.0
        );

        int score = calculator.calculateRiskScore(pattern);

        assertEquals(0, score);
        assertEquals("LOW", calculator.classifyRisk(score));
    }

    @Test
    void shouldReturnInsufficientDataForFewExecutions() {

        FailurePattern pattern = new FailurePattern(
                3, 3, 0, 0, 0, 0, 0.0
        );

        int score = calculator.calculateRiskScore(pattern);

        assertEquals(-1, score);
        assertEquals(
                "INSUFFICIENT_DATA",
                calculator.classifyRisk(score)
        );
    }

    @Test
    void shouldCalculateHighRiskForUnstableTest() {

        FailurePattern pattern = new FailurePattern(
                10, 5, 5, 5, 4, 2, 50.0
        );

        int score = calculator.calculateRiskScore(pattern);

        assertEquals(76, score);
        assertEquals("CRITICAL", calculator.classifyRisk(score));
    }

    @Test
    void shouldRejectNullPattern() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateRiskScore(null)
        );
    }
}
