
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;

public class PdfReportLauncher {

    public static void main(String[] args) {

        try {

            TestHistoryRepository repository =
                    new TestHistoryRepository();

            TestHealthMetrics metrics =
                    repository.getHealthMetrics();

            List<BrowserHealthMetrics> browserMetrics =
                    repository.getBrowserHealthMetrics();

            PdfReportGenerator generator =
                    new PdfReportGenerator();

            generator.generateReport(metrics, browserMetrics);

            System.out.println(
                    "PDF export completed successfully!");

        } catch (Exception e) {

            System.err.println("PDF export failed!");
            e.printStackTrace();

        }
    }
}
