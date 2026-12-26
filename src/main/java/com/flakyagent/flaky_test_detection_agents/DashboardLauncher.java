
package com.flakyagent.flaky_test_detection_agents;

import java.nio.file.Path;

public class DashboardLauncher {

    public static void main(String[] args) {

        try {

            // Use production database by default.
            // Pass a database path to select another database.
            String dbPath = (args.length > 0 && !args[0].isBlank())
                    ? args[0]
                    : "reports/test-history.db";

            System.out.println("Using database: " + dbPath);

            TestHistoryRepository repository =
                    new TestHistoryRepository("jdbc:sqlite:" + dbPath);

            TestHealthMetrics metrics =
                    repository.getHealthMetrics();

            DashboardGenerator generator =
                    new DashboardGenerator(
                            repository,
                            Path.of("reports", "test-health-dashboard.html")
                    );

            generator.generateDashboard(metrics);

            System.out.println("Dashboard refresh completed!");

        } catch (Exception e) {

            System.err.println("Dashboard generation failed!");
            e.printStackTrace();

        }
    }
}
