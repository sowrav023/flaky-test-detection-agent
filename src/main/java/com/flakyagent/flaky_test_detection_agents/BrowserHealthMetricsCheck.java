
package com.flakyagent.flaky_test_detection_agents;

public class BrowserHealthMetricsCheck {

    public static void main(String[] args) {

        TestHistoryRepository repository =
                new TestHistoryRepository();

        System.out.println("\n===== BROWSER HEALTH METRICS =====");

        for (BrowserHealthMetrics metrics :
                repository.getBrowserHealthMetrics()) {

            System.out.println("\nBrowser: " + metrics.getBrowser());
            System.out.println("Total Executions: "
                    + metrics.getTotalExecutions());
            System.out.println("Passed: " + metrics.getPassed());
            System.out.println("Failed: " + metrics.getFailed());
            System.out.println("Skipped: " + metrics.getSkipped());
            System.out.printf("Pass Rate: %.2f%%%n",
                    metrics.getPassRate());
        }

        System.out.println("\n==================================");
    }
}
