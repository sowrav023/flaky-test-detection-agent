
package com.flakyagent.flaky_test_detection_agents;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import org.testng.annotations.Test;

public class TestHistoryRepositoryTest {
	@Test
	public void shouldCountOnlyRecoveredTests() throws Exception {

	    Path database = Files.createTempFile("recovery-test-", ".db");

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
	                    ('TestA', 'chrome', 'FAIL', 100),
	                    ('TestA', 'chrome', 'PASS', 90),

	                    ('TestB', 'chrome', 'FAIL', 100),
	                    ('TestB', 'chrome', 'FAIL', 120),

	                    ('TestC', 'firefox', 'PASS', 80),

	                    ('TestD', 'edge', 'FAIL', 110),
	                    ('TestD', 'edge', 'SKIP', 0)
	                    """);
	        }

	        TestHistoryRepository repository =
	                new TestHistoryRepository(dbUrl);

	        int recoveredCount = repository.getRecoveredTestCount();

	        assertEquals(recoveredCount, 1);

	    } finally {
	        Files.deleteIfExists(database);
	    }
	}

    @Test
    public void shouldReturnOnlyLatestFailedExecutions() throws Exception {

        Path database = Files.createTempFile("test-history-", ".db");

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
                        ('TestA', 'chrome', 'FAIL', 100),
                        ('TestA', 'chrome', 'PASS', 90),
                        ('TestB', 'chrome', 'PASS', 80),
                        ('TestB', 'chrome', 'FAIL', 120),
                        ('TestC', 'firefox', 'FAIL', 110)
                        """);
            }

            TestHistoryRepository repository =
                    new TestHistoryRepository(dbUrl);

            List<TestExecution> failures =
                    repository.getLatestFailedExecutions();

            assertEquals(failures.size(), 2);

            assertTrue(failures.stream()
                    .anyMatch(test -> test.getTestName().equals("TestB")));

            assertTrue(failures.stream()
                    .anyMatch(test -> test.getTestName().equals("TestC")));

            assertTrue(failures.stream()
                    .noneMatch(test -> test.getTestName().equals("TestA")));

        } finally {
            Files.deleteIfExists(database);
        }
    }
}
