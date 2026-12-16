
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FailurePatternAnalyzerTest {

    private final FailurePatternAnalyzer analyzer =
            new FailurePatternAnalyzer();

    @Test
    void shouldDetectIntermittentFailures() {

        FailurePattern result = analyzer.analyze(
                List.of("PASS", "FAIL", "PASS",
                        "PASS", "FAIL", "PASS")
        );

        assertEquals(6, result.getTotalExecutions());
        assertEquals(4, result.getPassed());
        assertEquals(2, result.getFailed());
        assertEquals(4, result.getTransitions());
        assertEquals(1, result.getConsecutiveFailures());
        assertEquals(2, result.getRecoveryCount());
        assertEquals(33.33, result.getFailureRate());
    }

    @Test
    void shouldDetectConsecutiveFailures() {

        FailurePattern result = analyzer.analyze(
                List.of("PASS", "PASS", "FAIL",
                        "FAIL", "FAIL", "PASS")
        );

        assertEquals(3, result.getFailed());
        assertEquals(3, result.getConsecutiveFailures());
        assertEquals(1, result.getRecoveryCount());
    }

    @Test
    void shouldDetectStableExecution() {

        FailurePattern result = analyzer.analyze(
                List.of("PASS", "PASS", "PASS",
                        "PASS", "PASS")
        );

        assertEquals(0, result.getFailed());
        assertEquals(0, result.getTransitions());
        assertEquals(0, result.getRecoveryCount());
    }

    @Test
    void shouldIgnoreSkippedExecutions() {

        FailurePattern result = analyzer.analyze(
                List.of("PASS", "SKIP", "FAIL", "SKIP", "PASS")
        );

        assertEquals(3, result.getTotalExecutions());
        assertEquals(1, result.getFailed());
        assertEquals(2, result.getPassed());
    }
}
