
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;
import java.util.Map;

public class FlakyTestDetector {

    private final TestHistoryRepository repository =
            new TestHistoryRepository();

    private final FailurePatternAnalyzer patternAnalyzer =
            new FailurePatternAnalyzer();

    private final RiskScoreCalculator riskScoreCalculator =
            new RiskScoreCalculator();

    private final RiskTrendAnalyzer riskTrendAnalyzer =
            new RiskTrendAnalyzer();

    private final TestRecommendationEngine recommendationEngine =
            new TestRecommendationEngine();

    public void generateReport() {

        List<FlakyTestSummary> summaries =
                repository.getTestSummaries();

        Map<String, Map<String, List<String>>> executionHistory =
                repository.getExecutionHistory();

        System.out.println("\n");
        System.out.println("==============================================");
        System.out.println("          FLAKY TEST DETECTION AGENT");
        System.out.println("==============================================");

        if (summaries.isEmpty()) {
            System.out.println("No execution history found.");
            return;
        }

        // Existing reliability counters
        int flakyCount = 0;
        int stableCount = 0;
        int insufficientCount = 0;
        int consistentFailureCount = 0;

        int lowCount = 0;
        int mediumCount = 0;
        int highCount = 0;

        // New risk counters
        int riskLowCount = 0;
        int riskMediumCount = 0;
        int riskHighCount = 0;
        int riskCriticalCount = 0;
        int riskInsufficientCount = 0;

        for (FlakyTestSummary summary : summaries) {

            System.out.println("\n" + summary);

            // Existing reliability classification
            switch (summary.getClassification()) {

                case "STABLE":
                    stableCount++;
                    break;

                case "CONSISTENT_FAILURE":
                    consistentFailureCount++;
                    break;

                case "INSUFFICIENT_DATA":
                    insufficientCount++;
                    break;

                case "LOW":
                    flakyCount++;
                    lowCount++;
                    break;

                case "MEDIUM":
                    flakyCount++;
                    mediumCount++;
                    break;

                case "HIGH":
                    flakyCount++;
                    highCount++;
                    break;

                default:
                    System.out.println(
                            "WARNING: Unknown classification: "
                            + summary.getClassification()
                    );
                    break;
            }

            // Retrieve execution history for this test and browser
            List<String> statuses = executionHistory
                    .getOrDefault(
                            summary.getTestName(),
                            Map.of()
                    )
                    .getOrDefault(
                            summary.getBrowser(),
                            List.of()
                    );

            // Analyze execution patterns
            FailurePattern pattern =
                    patternAnalyzer.analyze(statuses);

            System.out.println("\n----- FAILURE PATTERN ANALYSIS -----");

            System.out.println(
                    "Total executions: "
                    + pattern.getTotalExecutions()
            );

            System.out.println(
                    "Passed: " + pattern.getPassed()
            );

            System.out.println(
                    "Failed: " + pattern.getFailed()
            );

            System.out.println(
                    "Failure rate: "
                    + pattern.getFailureRate() + "%"
            );

            System.out.println(
                    "Status transitions: "
                    + pattern.getTransitions()
            );

            System.out.println(
                    "Maximum consecutive failures: "
                    + pattern.getConsecutiveFailures()
            );

            System.out.println(
                    "Recovery count: "
                    + pattern.getRecoveryCount()
            );

            System.out.println("------------------------------------");

            // New advanced risk scoring
            int riskScore =
                    riskScoreCalculator.calculateRiskScore(pattern);

            String riskClassification =
                    riskScoreCalculator.classifyRisk(riskScore);

            System.out.println("\n----- ADVANCED RISK ASSESSMENT -----");

            if (riskScore < 0) {
                System.out.println("Risk score: N/A");
            } else {
                System.out.println(
                        "Risk score: " + riskScore + "/100"
                );
            }

            System.out.println(
                    "Risk classification: " + riskClassification
            );

            System.out.println("------------------------------------");

            // Count risk classifications
            switch (riskClassification) {

                case "LOW":
                    riskLowCount++;
                    break;

                case "MEDIUM":
                    riskMediumCount++;
                    break;

                case "HIGH":
                    riskHighCount++;
                    break;

                case "CRITICAL":
                    riskCriticalCount++;
                    break;

                case "INSUFFICIENT_DATA":
                    riskInsufficientCount++;
                    break;

                default:
                    System.out.println(
                            "WARNING: Unknown risk classification: "
                            + riskClassification
                    );
                    break;
            }

         // Historical risk trend analysis
         RiskTrendAnalyzer.RiskTrendResult trendResult =
                 riskTrendAnalyzer.analyze(statuses, 10);

         System.out.println("\n----- HISTORICAL RISK TREND -----");

         System.out.println("Window size: 10 executions");

         System.out.println(
                 "Window scores: " + trendResult.getWindowScores()
         );

         if ("INSUFFICIENT_DATA".equals(trendResult.getTrend())) {

             System.out.println("First risk score: N/A");
             System.out.println("Latest risk score: N/A");
             System.out.println("Risk change: N/A");

         } else {

             System.out.println(
                     "First risk score: " + trendResult.getFirstScore()
             );

             System.out.println(
                     "Latest risk score: " + trendResult.getLatestScore()
             );

             int change = trendResult.getScoreChange();

             System.out.println(
                     "Risk change: " + (change > 0 ? "+" : "") + change
             );
         }

         System.out.println("Trend: " + trendResult.getTrend());

         System.out.println("---------------------------------");


     // Rule-based test recommendations
        System.out.println("\n===== TEST RECOMMENDATIONS =====");

        List<String> recommendations =
                recommendationEngine.generateRecommendations(
                        pattern,
                        riskScore,
                        trendResult.getTrend()
                );

        for (int i = 0; i < recommendations.size(); i++) {
            System.out.println((i + 1) + ". " + recommendations.get(i));
        }

        System.out.println("================================");

       }

        // Existing reliability summary
        System.out.println("\n");
        System.out.println("============= RELIABILITY SUMMARY =============");

        System.out.println(
                "Total test/browser combinations: "
                + summaries.size()
        );

        System.out.println("Stable: " + stableCount);
        System.out.println("Flaky: " + flakyCount);
        System.out.println("  Low instability: " + lowCount);
        System.out.println("  Medium instability: " + mediumCount);
        System.out.println("  High instability: " + highCount);

        System.out.println(
                "Consistently failing: "
                + consistentFailureCount
        );

        System.out.println(
                "Insufficient data: "
                + insufficientCount
        );

        System.out.println("==============================================");

        // New risk summary
        System.out.println("\n");
        System.out.println("============= RISK ASSESSMENT SUMMARY =============");

        System.out.println("Low risk: " + riskLowCount);
        System.out.println("Medium risk: " + riskMediumCount);
        System.out.println("High risk: " + riskHighCount);
        System.out.println("Critical risk: " + riskCriticalCount);

        System.out.println(
                "Insufficient risk data: " + riskInsufficientCount
        );

        System.out.println("===================================================");
    }

    public static void main(String[] args) {

        FlakyTestDetector detector =
                new FlakyTestDetector();

        detector.generateReport();
    }
}
