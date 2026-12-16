package com.flakyagent.flaky_test_detection_agents;


import com.flakyagent.flaky_test_detection_agents.TestExecution;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestResultRepository {

    private static final String DB_URL =
            "jdbc:sqlite:reports/test-history.db";

    public TestResultRepository() {
        initializeDatabase();
    }

    private Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {

        try {
            Files.createDirectories(
                    Path.of("reports")
            );

            String sql = """
                CREATE TABLE IF NOT EXISTS test_executions (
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
                """;

            try (Connection connection = getConnection();
                 Statement statement = connection.createStatement()) {

                statement.execute(sql);
            }

            System.out.println(
                    "Database initialized successfully."
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Database initialization failed", e
            );
        }
    }

    public synchronized void saveExecution(
            TestExecution execution) {

        String sql = """
            INSERT INTO test_executions (
                test_name,
                browser,
                status,
                duration_ms,
                exception_class,
                error_message,
                screenshot_path,
                execution_time
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, execution.getTestName());
            statement.setString(2, execution.getBrowser());
            statement.setString(3, execution.getStatus());
            statement.setLong(4, execution.getDuration());
            statement.setString(5, execution.getExceptionClass());
            statement.setString(6, execution.getErrorMessage());
            statement.setString(7, execution.getScreenshotPath());
            statement.setString(8, execution.getExecutionTime());

            statement.executeUpdate();

            System.out.println(
                    "Execution saved: " + execution.getTestName()
            );

        } catch (Exception e) {
            System.err.println(
                    "Could not save execution: " + e.getMessage()
            );
        }
    }
}
