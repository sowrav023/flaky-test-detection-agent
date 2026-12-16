
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlakyHistoryIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldDetectFlakyTestFromSQLiteHistory() throws Exception {

        Path databasePath = tempDir.resolve("test-history.db");

        String dbUrl = "jdbc:sqlite:" + databasePath;

        // Create isolated test database and table
        try (Connection connection =
                     DriverManager.getConnection(dbUrl);
             PreparedStatement statement =
                     connection.prepareStatement("""
                         CREATE TABLE test_executions (
                             id INTEGER PRIMARY KEY AUTOINCREMENT,
                             test_name TEXT NOT NULL,
                             browser TEXT,
                             status TEXT,
                             duration_ms INTEGER,
                             exception_class TEXT,
                             error_message TEXT,
                             screenshot_path TEXT,
                             execution_time TEXT
                         )
                         """)) {

            statement.execute();
        }

        // Insert 7 PASS and 3 FAIL records
        try (Connection connection =
                     DriverManager.getConnection(dbUrl);
             PreparedStatement statement =
                     connection.prepareStatement("""
                         INSERT INTO test_executions
                         (test_name, browser, status, duration_ms)
                         VALUES (?, ?, ?, ?)
                         """)) {

            for (int i = 0; i < 10; i++) {

                statement.setString(
                        1, "FlakyDemoTest.verifyLogin");

                statement.setString(2, "chrome");

                statement.setString(
                        3, i < 7 ? "PASS" : "FAIL");

                statement.setInt(4, 1000);

                statement.executeUpdate();
            }
        }

        // Retrieve historical records
        TestHistoryRepository repository =
                new TestHistoryRepository(dbUrl);

        List<FlakyTestSummary> summaries =
                repository.getTestSummaries();

        assertEquals(1, summaries.size());

        FlakyTestSummary summary = summaries.get(0);

        assertEquals(7, summary.getPassed());
        assertEquals(3, summary.getFailed());
        assertEquals(10, summary.getTotal());

        assertEquals(30.0, summary.getFlakinessRate());
        assertEquals("MEDIUM", summary.getClassification());
    }
}
