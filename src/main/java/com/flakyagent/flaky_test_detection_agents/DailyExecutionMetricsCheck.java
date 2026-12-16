package com.flakyagent.flaky_test_detection_agents;

import java.util.List;

public class DailyExecutionMetricsCheck {

    public static void main(String[] args) {

        TestHistoryRepository repository =
                new TestHistoryRepository();

        List<DailyExecutionMetrics> metrics =
                repository.getDailyExecutionMetrics();

        System.out.println("===== DAILY EXECUTION TREND =====");

        for (DailyExecutionMetrics daily : metrics) {

            System.out.println("\nDate: " + daily.getExecutionDate());
            System.out.println("Total: " + daily.getTotalExecutions());
            System.out.println("Passed: " + daily.getPassed());
            System.out.println("Failed: " + daily.getFailed());
            System.out.println("Skipped: " + daily.getSkipped());

            System.out.printf("Pass Rate: %.2f%%%n",
                    daily.getPassRate());

            System.out.printf("Failure Rate: %.2f%%%n",
                    daily.getFailureRate());
        }

        System.out.println("\n=================================");
    }
}
