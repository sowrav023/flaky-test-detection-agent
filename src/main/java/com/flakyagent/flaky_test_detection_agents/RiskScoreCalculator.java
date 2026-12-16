
package com.flakyagent.flaky_test_detection_agents;

public class RiskScoreCalculator {

    public int calculateRiskScore(FailurePattern pattern) {

        if (pattern == null) {
            throw new IllegalArgumentException(
                    "FailurePattern cannot be null"
            );
        }

        int total = pattern.getTotalExecutions();

        // Insufficient history: do not assign a misleading score.
        if (total < 5) {
            return -1;
        }

        double score = 0.0;

        // 1. Failure rate: maximum 40 points
        score += Math.min(
                pattern.getFailureRate() * 0.8,
                40.0
        );

        // 2. Consecutive failures: maximum 25 points
        score += Math.min(
                pattern.getConsecutiveFailures() * 5.0,
                25.0
        );

        // 3. Status transitions: maximum 20 points
        score += Math.min(
                pattern.getTransitions() * 2.0,
                20.0
        );

        // 4. Recovery patterns: maximum 15 points
        score += Math.min(
                pattern.getRecoveryCount() * 3.0,
                15.0
        );

        return (int) Math.round(
                Math.min(score, 100.0)
        );
    }

    public String classifyRisk(int score) {

        if (score < 0) {
            return "INSUFFICIENT_DATA";
        }

        if (score <= 24) {
            return "LOW";
        }

        if (score <= 49) {
            return "MEDIUM";
        }

        if (score <= 74) {
            return "HIGH";
        }

        return "CRITICAL";
    }
}
