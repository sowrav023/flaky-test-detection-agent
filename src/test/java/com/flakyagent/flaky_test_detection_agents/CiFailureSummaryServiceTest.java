package com.flakyagent.flaky_test_detection_agents;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Map;

import org.testng.annotations.Test;

public class CiFailureSummaryServiceTest {

    @Test
    public void shouldGenerateCorrectCiFailureSummary() throws Exception {

        Path database = Files.createTempFile("ci-summary-", ".db");

        try {
            String dbUrl = "jdbc:sqlite:" + database.toAbsolutePath();

            try (Connection connection = DriverManager.getConnection(dbUrl);
                 Statement statement = connection.createStatement()) {

                statement.execute("""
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
                        """);

                statement.execute("""
                        INSERT INTO test_executions
                        (test_name, browser, status, duration_ms,
                         exception_class, error_message)
                        VALUES
                        ('TestA', 'chrome', 'FAIL', 100,
                         'TimeoutException', 'Element not found'),

                        ('TestA', 'chrome', 'PASS', 90,
                         NULL, NULL),

                        ('TestB', 'firefox', 'FAIL', 120,
                         'NoSuchElementException', 'Login button missing')
                        """);
            }

            TestHistoryRepository repository =
                    new TestHistoryRepository(dbUrl);

            CiFailureSummaryService service =
                    new CiFailureSummaryService(repository);

            Map<String, Object> summary = service.generateSummary();

            assertEquals(summary.get("historicalFailures"), 2);
            assertEquals(summary.get("unresolvedFailures"), 1);
            assertEquals(summary.get("recoveredTests"), 1);
            assertEquals(summary.get("healthStatus"), "UNRESOLVED_FAILURES");

            Map<String, Integer> breakdown =
                    (Map<String, Integer>) summary.get("failureBreakdown");

            assertEquals(breakdown.values().stream()
                    .mapToInt(Integer::intValue).sum(), 2);

            assertTrue(breakdown.size() > 0);

        } finally {
            Files.deleteIfExists(database);
        }
    }

    @Test
    public void shouldReportHealthyWhenNoUnresolvedFailuresExist()
            throws Exception {

        Path database = Files.createTempFile("ci-healthy-", ".db");

        try {
            String dbUrl = "jdbc:sqlite:" + database.toAbsolutePath();

            try (Connection connection = DriverManager.getConnection(dbUrl);
                 Statement statement = connection.createStatement()) {

                statement.execute("""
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
                        """);

                statement.execute("""
                        INSERT INTO test_executions
                        (test_name, browser, status, duration_ms)
                        VALUES
                        ('TestA', 'chrome', 'PASS', 90)
                        """);
            }

            TestHistoryRepository repository =
                    new TestHistoryRepository(dbUrl);

            CiFailureSummaryService service =
                    new CiFailureSummaryService(repository);

            Map<String, Object> summary = service.generateSummary();

            assertEquals(summary.get("historicalFailures"), 0);
            assertEquals(summary.get("unresolvedFailures"), 0);
            assertEquals(summary.get("recoveredTests"), 0);
            assertEquals(summary.get("healthStatus"), "HEALTHY");

        } finally {
            Files.deleteIfExists(database);
        }
    }
}