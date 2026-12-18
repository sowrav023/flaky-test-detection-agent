
package com.flakyagent.flaky_test_detection_agents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class CsvReportGenerator {

    public void generateReport(
            TestHealthMetrics metrics,
            List<BrowserHealthMetrics> browserMetrics)
            throws IOException {

        Path reportPath =
                Path.of("reports", "test-health-report.csv");

        Files.createDirectories(reportPath.getParent());

        StringBuilder csv = new StringBuilder();

        // 1. Overall test metrics
        csv.append("TEST HEALTH SUMMARY\n");
        csv.append("Metric,Value\n");

        csv.append("Total Executions,")
                .append(metrics.getTotalExecutions()).append("\n");

        csv.append("Passed Tests,")
                .append(metrics.getPassed()).append("\n");

        csv.append("Failed Tests,")
                .append(metrics.getFailed()).append("\n");

        csv.append("Skipped Tests,")
                .append(metrics.getSkipped()).append("\n");

        csv.append("Pass Rate,")
                .append(String.format(Locale.ROOT, "%.2f%%",
                        metrics.getPassRate())).append("\n");

        csv.append("Failure Rate,")
                .append(String.format(Locale.ROOT, "%.2f%%",
                        metrics.getFailureRate())).append("\n");

        csv.append("Flaky Tests,")
                .append(metrics.getFlakyTests()).append("\n\n");

        // 2. Browser-wise metrics
        csv.append("BROWSER-WISE HEALTH STATISTICS\n");

        csv.append("Browser,Total,Passed,Failed,Skipped,Pass Rate\n");

        for (BrowserHealthMetrics browser : browserMetrics) {

            csv.append(escapeCsv(browser.getBrowser())).append(",");

            csv.append(browser.getTotalExecutions()).append(",");
            csv.append(browser.getPassed()).append(",");
            csv.append(browser.getFailed()).append(",");
            csv.append(browser.getSkipped()).append(",");

            csv.append(String.format(Locale.ROOT, "%.2f%%",
                    browser.getPassRate()));

            csv.append("\n");
        }

        // 3. Failure analysis
        csv.append("\nFAILURE ANALYSIS REPORT\n");

        csv.append(
                "Test Name,Browser,Exception Class,Error Message,"
                + "Failure Category,Explanation,Recommendation,"
                + "Execution Time,Screenshot Path\n"
        );

        FailureAnalysisService analysisService =
                new FailureAnalysisService();

        List<FailureAnalysisResult> failures =
                analysisService.analyzeFailures();

        for (FailureAnalysisResult failure : failures) {

            csv.append(escapeCsv(failure.testName())).append(",");
            csv.append(escapeCsv(failure.browser())).append(",");
            csv.append(escapeCsv(failure.exceptionClass())).append(",");
            csv.append(escapeCsv(failure.errorMessage())).append(",");
            csv.append(escapeCsv(
                    failure.category() == null
                            ? null
                            : failure.category().name()
            )).append(",");
            csv.append(escapeCsv(failure.explanation())).append(",");
            csv.append(escapeCsv(failure.recommendation())).append(",");
            csv.append(escapeCsv(failure.executionTime())).append(",");
            csv.append(escapeCsv(failure.screenshotPath()));

            csv.append("\n");
        }

        Files.writeString(reportPath, csv.toString());

        System.out.println(
                "CSV report generated: "
                + reportPath.toAbsolutePath());

        System.out.println(
                "Failure analyses included: " + failures.size());
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
