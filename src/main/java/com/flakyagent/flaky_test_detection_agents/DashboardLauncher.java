package com.flakyagent.flaky_test_detection_agents;

public class DashboardLauncher {

    public static void main(String[] args) {

        try {
            TestHistoryRepository repository =
                    new TestHistoryRepository();

            TestHealthMetrics metrics =
                    repository.getHealthMetrics();

            DashboardGenerator generator =
                    new DashboardGenerator();

            generator.generateDashboard(metrics);

            System.out.println("Dashboard refresh completed!");

        } catch (Exception e) {
            System.err.println("Dashboard generation failed!");
            e.printStackTrace();
        }
    }
}
