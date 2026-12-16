
package com.flakyagent.flaky_test_detection_agents;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RiskTrendAnalyzer {

    private final FailurePatternAnalyzer patternAnalyzer =
            new FailurePatternAnalyzer();

    private final RiskScoreCalculator riskScoreCalculator =
            new RiskScoreCalculator();

    public RiskTrendResult analyze(
            List<String> statuses,
            int windowSize) {

        if (statuses == null) {
            throw new IllegalArgumentException(
                    "Execution statuses cannot be null"
            );
        }

        if (windowSize < 5) {
            throw new IllegalArgumentException(
                    "Window size must be at least 5"
            );
        }

        // Keep only valid PASS/FAIL executions in chronological order.
        List<String> validStatuses = new ArrayList<>();

        for (String status : statuses) {
            if (status == null) {
                continue;
            }

            String normalized = status.trim().toUpperCase(Locale.ROOT);

            if (normalized.equals("PASS") || normalized.equals("FAIL")) {
                validStatuses.add(normalized);
            }
        }

        // Calculate risk for each complete window.
        List<Integer> windowScores = new ArrayList<>();

        for (int start = 0;
             start + windowSize <= validStatuses.size();
             start += windowSize) {

            List<String> window = validStatuses.subList(
                    start,
                    start + windowSize
            );

            FailurePattern pattern = patternAnalyzer.analyze(window);

            int score = riskScoreCalculator.calculateRiskScore(pattern);

            windowScores.add(score);
        }

        // At least two windows are needed to identify a trend.
        if (windowScores.size() < 2) {
            return new RiskTrendResult(
                    -1,
                    -1,
                    0,
                    "INSUFFICIENT_DATA",
                    windowScores
            );
        }

        int firstScore = windowScores.get(0);

        int latestScore =
                windowScores.get(windowScores.size() - 1);

        int scoreChange = latestScore - firstScore;

        String trend;

        if (scoreChange > 0) {
            trend = "RISK_INCREASING";
        } else if (scoreChange < 0) {
            trend = "RISK_DECREASING";
        } else {
            trend = "NO_CHANGE";
        }

        return new RiskTrendResult(
                firstScore,
                latestScore,
                scoreChange,
                trend,
                windowScores
        );
    }

    public static class RiskTrendResult {

        private final int firstScore;
        private final int latestScore;
        private final int scoreChange;
        private final String trend;
        private final List<Integer> windowScores;

        public RiskTrendResult(
                int firstScore,
                int latestScore,
                int scoreChange,
                String trend,
                List<Integer> windowScores) {

            this.firstScore = firstScore;
            this.latestScore = latestScore;
            this.scoreChange = scoreChange;
            this.trend = trend;
            this.windowScores = List.copyOf(windowScores);
        }

        public int getFirstScore() {
            return firstScore;
        }

        public int getLatestScore() {
            return latestScore;
        }

        public int getScoreChange() {
            return scoreChange;
        }

        public String getTrend() {
            return trend;
        }

        public List<Integer> getWindowScores() {
            return windowScores;
        }

        @Override
        public String toString() {
            return "RiskTrendResult{" +
                    "firstScore=" + firstScore +
                    ", latestScore=" + latestScore +
                    ", scoreChange=" + scoreChange +
                    ", trend='" + trend + '\'' +
                    ", windowScores=" + windowScores +
                    '}';
        }
    }
}
