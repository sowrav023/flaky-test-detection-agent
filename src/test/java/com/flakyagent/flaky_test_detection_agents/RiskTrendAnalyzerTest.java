
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiskTrendAnalyzerTest {

    private final RiskTrendAnalyzer analyzer =
            new RiskTrendAnalyzer();

    @Test
    void shouldDetectIncreasingRisk() {

        List<String> statuses = new ArrayList<>();

        // First window: 10 successful executions.
        statuses.addAll(
                java.util.Collections.nCopies(10, "PASS")
        );

        // Second window: 5 passes followed by 5 failures.
        statuses.addAll(List.of(
                "PASS", "PASS", "PASS", "PASS", "PASS",
                "FAIL", "FAIL", "FAIL", "FAIL", "FAIL"
        ));

        RiskTrendAnalyzer.RiskTrendResult result =
                analyzer.analyze(statuses, 10);

        assertEquals("RISK_INCREASING", result.getTrend());
        assertEquals(0, result.getFirstScore());
        assertEquals(67, result.getLatestScore());
        assertEquals(67, result.getScoreChange());
    }

    @Test
    void shouldDetectDecreasingRisk() {

        List<String> statuses = new ArrayList<>();

        // First window: unstable executions.
        statuses.addAll(List.of(
                "PASS", "PASS", "PASS", "PASS", "PASS",
                "FAIL", "FAIL", "FAIL", "FAIL", "FAIL"
        ));

        // Second window: 10 successful executions.
        statuses.addAll(
                java.util.Collections.nCopies(10, "PASS")
        );

        RiskTrendAnalyzer.RiskTrendResult result =
                analyzer.analyze(statuses, 10);

        assertEquals("RISK_DECREASING", result.getTrend());
        assertEquals(67, result.getFirstScore());
        assertEquals(0, result.getLatestScore());
        assertEquals(-67, result.getScoreChange());
    }

    @Test
    void shouldDetectNoChange() {

        List<String> statuses = new ArrayList<>();

        statuses.addAll(
                java.util.Collections.nCopies(20, "PASS")
        );

        RiskTrendAnalyzer.RiskTrendResult result =
                analyzer.analyze(statuses, 10);

        assertEquals("NO_CHANGE", result.getTrend());
        assertEquals(0, result.getFirstScore());
        assertEquals(0, result.getLatestScore());
        assertEquals(0, result.getScoreChange());
    }

    @Test
    void shouldReturnInsufficientDataForOneWindow() {

        List<String> statuses =
                java.util.Collections.nCopies(10, "PASS");

        RiskTrendAnalyzer.RiskTrendResult result =
                analyzer.analyze(statuses, 10);

        assertEquals("INSUFFICIENT_DATA", result.getTrend());
        assertEquals(-1, result.getFirstScore());
        assertEquals(-1, result.getLatestScore());
    }

    @Test
    void shouldRejectNullStatuses() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(null, 10)
        );
    }

    @Test
    void shouldRejectWindowSizeBelowFive() {

        List<String> statuses =
                java.util.Collections.nCopies(10, "PASS");

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(statuses, 4)
        );
    }
}
