package com.flakyagent.flaky_test_detection_agents;

public class TestHealthMetricsCheck {

    public static void main(String[] args) {

        TestHistoryRepository repository =
                new TestHistoryRepository();

        TestHealthMetrics metrics =
                repository.getHealthMetrics();

        System.out.println("\n===== TEST HEALTH METRICS =====");

        DashboardGenerator generator = new DashboardGenerator();

        try {
            generator.generateDashboard(metrics);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }

        System.out.println(
                "Total Executions: " +
                metrics.getTotalExecutions());

        System.out.println(
                "Passed: " + metrics.getPassed());

        System.out.println(
                "Failed: " + metrics.getFailed());

        System.out.println(
                "Skipped: " + metrics.getSkipped());

        System.out.printf(
                "Pass Rate: %.2f%%%n",
                metrics.getPassRate());

        System.out.printf(
                "Failure Rate: %.2f%%%n",
                metrics.getFailureRate());

        System.out.println(
                "Flaky Tests: " + metrics.getFlakyTests());

        System.out.println("===============================\n");

    }
}
