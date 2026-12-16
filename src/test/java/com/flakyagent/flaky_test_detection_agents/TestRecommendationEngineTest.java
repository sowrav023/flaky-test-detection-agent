
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestRecommendationEngineTest {

    private final TestRecommendationEngine engine =
            new TestRecommendationEngine();

    private final FailurePatternAnalyzer analyzer =
            new FailurePatternAnalyzer();

    @Test
    void shouldRecommendMoreExecutionsForInsufficientData() {

        FailurePattern pattern =
                analyzer.analyze(List.of("PASS", "FAIL", "PASS"));

        List<String> result =
                engine.generateRecommendations(pattern, -1,
                        "INSUFFICIENT_DATA");

        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("sufficient historical data"));
    }

    @Test
    void shouldRecommendInvestigationForConsecutiveFailures() {

        FailurePattern pattern =
                analyzer.analyze(List.of(
                        "PASS", "PASS", "FAIL",
                        "FAIL", "FAIL", "FAIL"
                ));

        List<String> result =
                engine.generateRecommendations(pattern, 80,
                        "RISK_INCREASING");

        assertTrue(result.stream().anyMatch(
                r -> r.contains("consecutive failures")));
    }

    @Test
    void shouldRecommendMonitoringForStableTest() {

        FailurePattern pattern =
                analyzer.analyze(List.of(
                        "PASS", "PASS", "PASS",
                        "PASS", "PASS", "PASS"
                ));

        List<String> result =
                engine.generateRecommendations(pattern, 0,
                        "NO_CHANGE");

        assertTrue(result.stream().anyMatch(
                r -> r.contains("No significant reliability issues")));
    }

    @Test
    void shouldRejectNullPattern() {

        assertThrows(IllegalArgumentException.class,
                () -> engine.generateRecommendations(
                        null, 0, "NO_CHANGE"));
    }
}
