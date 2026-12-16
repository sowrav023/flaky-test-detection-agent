
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;

public class CsvReportLauncher {

    public static void main(String[] args) {

        try {
            TestHistoryRepository repository =
                    new TestHistoryRepository();

            TestHealthMetrics metrics =
                    repository.getHealthMetrics();

            List<BrowserHealthMetrics> browserMetrics =
                    repository.getBrowserHealthMetrics();

            CsvReportGenerator generator =
                    new CsvReportGenerator();

            generator.generateReport(metrics, browserMetrics);

            System.out.println("CSV export completed successfully!");

        } catch (Exception e) {
            System.err.println("CSV export failed!");
            e.printStackTrace();
        }
    }
}
