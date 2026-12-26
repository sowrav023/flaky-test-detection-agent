package com.flakyagent.flaky_test_detection_agents;

import java.nio.file.Path;
import java.util.Map;

public class CiFailureSummaryLauncher {

    public static void main(String[] args) {

        try {
            TestHistoryRepository repository =
                    new TestHistoryRepository();

            CiFailureSummaryService service =
                    new CiFailureSummaryService(repository);

            Map<String, Object> summary =
                    service.generateSummary();

            CiFailureSummaryGenerator generator =
                    new CiFailureSummaryGenerator();

            Path outputPath = Path.of(
                    "reports",
                    "ci-failure-summary.md");

            generator.generateReport(summary, outputPath);

            System.out.println(
                    "CI failure summary generated: " + outputPath);

        } catch (Exception e) {
            System.err.println(
                    "CI failure summary generation failed!");
            e.printStackTrace();
            System.exit(1);
        }
    }
}