
package com.flakyagent.flaky_test_detection_agents;

import java.util.ArrayList;
import java.util.List;

public class TestRecommendationEngine {

    public List<String> generateRecommendations(
            FailurePattern pattern,
            int riskScore,
            String riskTrend) {

        if (pattern == null) {
            throw new IllegalArgumentException(
                    "FailurePattern cannot be null");
        }

        List<String> recommendations = new ArrayList<>();

        int total = pattern.getTotalExecutions();
        int failed = pattern.getFailed();
        int consecutiveFailures =
                pattern.getConsecutiveFailures();
        int transitions = pattern.getTransitions();
        int recoveries = pattern.getRecoveryCount();

        // Insufficient execution history
        if (total < 5 || riskScore < 0) {
            recommendations.add(
                    "Execute this test more frequently to collect sufficient historical data.");
            return recommendations;
        }

        // Repeated consecutive failures
        if (consecutiveFailures >= 3) {
            recommendations.add(
                    "Investigate repeated consecutive failures immediately.");
        }

        // Frequent PASS/FAIL transitions
        if (transitions >= 3) {
            recommendations.add(
                    "Investigate environmental instability, timing issues, and external dependencies.");
        }

        // High failure rate
        if (pattern.getFailureRate() > 30) {
            recommendations.add(
                    "Prioritise this test for debugging because its failure rate is high.");
        } else if (pattern.getFailureRate() > 10) {
            recommendations.add(
                    "Review recent failures and identify recurring error patterns.");
        }

        // Repeated recoveries
        if (recoveries >= 2) {
            recommendations.add(
                    "Investigate intermittent failures and possible race conditions.");
        }

        // Risk score recommendations
        if (riskScore >= 75) {
            recommendations.add(
                    "Mark this test as critical and prioritise investigation.");
        } else if (riskScore >= 50) {
            recommendations.add(
                    "Schedule this test for priority investigation.");
        } else if (riskScore >= 25) {
            recommendations.add(
                    "Monitor this test closely in upcoming executions.");
        }

        // Historical trend
        if ("RISK_INCREASING".equals(riskTrend)) {
            recommendations.add(
                    "Historical risk is increasing. Investigate recent execution changes.");
        } else if ("RISK_DECREASING".equals(riskTrend)) {
            recommendations.add(
                    "Historical risk is decreasing. Continue monitoring to confirm improvement.");
        }

        // No problems detected
        if (recommendations.isEmpty()) {
            recommendations.add(
                    "No significant reliability issues detected. Continue monitoring execution stability.");
        }

        return recommendations;
    }
}
