
package com.flakyagent.flaky_test_detection_agents;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;

public class AiFailureAnalysisDemoLauncher {

    public static void main(String[] args) throws Exception {

        Path database = Files.createTempFile(
                "flaky-agent-ai-demo-", ".db");

        String dbUrl = "jdbc:sqlite:" + database.toAbsolutePath();

        try {
            createSampleFailure(dbUrl);

            TestHistoryRepository repository =
                    new TestHistoryRepository(dbUrl);

            FailureAnalysisService ruleService =
                    new FailureAnalysisService(
                            repository, new FailureClassifier());

            AiFailureAnalysisService aiService =
                    new AiFailureAnalysisService();

            HistoricalAiFailureAnalysisService service =
                    new HistoricalAiFailureAnalysisService(
                            ruleService, aiService);

            List<FailureAnalysisResult> failures =
                    service.getHistoricalFailures();

            System.out.println("\n===== SAMPLE FAILURE =====");
            System.out.println("Failures found: " + failures.size());

            AiFailureAnalysisResult result =
                    service.analyzeFailureByIndex(0);

            System.out.println("\n===== AI FAILURE ANALYSIS =====");
            System.out.println("Test: " + result.testName());
            System.out.println("Browser: " + result.browser());
            System.out.println("Category: " + result.failureCategory());
            System.out.println("Root cause: " + result.likelyRootCause());
            System.out.println("Possible causes: " + result.possibleCauses());
            System.out.println("Recommended fix: " + result.recommendedFix());
            System.out.println("Suggested code:\n" + result.suggestedCode());
            System.out.println("Confidence: " + result.confidence());
            
            System.out.println("\n===== PARSED AI ANALYSIS =====");
            System.out.println("Test Name: " + result.testName());
            System.out.println("Browser: " + result.browser());
            System.out.println("Category: " + result.failureCategory());
            System.out.println("Root Cause: " + result.likelyRootCause());
            System.out.println("Possible Causes: " + result.possibleCauses());
            System.out.println("Recommended Fix: " + result.recommendedFix());
            System.out.println("Suggested Code: " + result.suggestedCode());
            System.out.println("Confidence: " + result.confidence());

        } finally {
            Files.deleteIfExists(database);
        }
    }

    private static void createSampleFailure(String dbUrl)
            throws Exception {

        String createTable = """
                CREATE TABLE test_executions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    test_name TEXT,
                    browser TEXT,
                    status TEXT,
                    duration_ms INTEGER,
                    exception_class TEXT,
                    error_message TEXT,
                    screenshot_path TEXT,
                    execution_time TEXT
                )
                """;

        String insertFailure = """
                INSERT INTO test_executions (
                    test_name, browser, status, duration_ms,
                    exception_class, error_message,
                    screenshot_path, execution_time
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(dbUrl);
             Statement statement = connection.createStatement()) {

            statement.execute(createTable);

            try (PreparedStatement insert =
                         connection.prepareStatement(insertFailure)) {

                insert.setString(1, "LoginTest");
                insert.setString(2, "chrome");
                insert.setString(3, "FAIL");
                insert.setLong(4, 10000);
                insert.setString(5,
                        "org.openqa.selenium.TimeoutException");
                insert.setString(6,
                        "Expected condition failed: waiting for element "
                        + "to be clickable.");
                insert.setString(7, null);
                insert.setString(8, Instant.now().toString());

                insert.executeUpdate();
            }
        }
    }
}
