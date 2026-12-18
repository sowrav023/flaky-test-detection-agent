
package com.flakyagent.flaky_test_detection_agents;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DashboardGeneratorTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldGenerateDashboardWithHealthMetrics() throws Exception {

        Path databasePath = tempDir.resolve("test-history.db");
        String dbUrl = "jdbc:sqlite:" + databasePath;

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
                (test_name, browser, status, duration_ms, execution_time)
                VALUES
                ('HomePageTest', 'chrome', 'PASS', 500,
                 '2026-12-18T10:00:00Z')
                """);
        }

        TestHistoryRepository repository =
                new TestHistoryRepository(dbUrl);

        TestHealthMetrics metrics =
                repository.getHealthMetrics();

        Path outputPath =
                tempDir.resolve("test-health-dashboard.html");

        DashboardGenerator generator =
                new DashboardGenerator(repository, outputPath);

        generator.generateDashboard(metrics);

        assertTrue(Files.exists(outputPath));

        String html = Files.readString(outputPath);

        assertTrue(html.contains("Test Health Dashboard"));
        assertTrue(html.contains("HomePageTest") == false);
        assertTrue(html.contains("Total Analyzed Failures"));
        assertTrue(html.contains("No historical failures found."));
        assertTrue(html.contains("No failure data available yet."));
        assertTrue(html.contains("failureCategoryChart"));
        assertFalse(html.contains("{{total}}"));
        assertFalse(html.contains("{{failureRows}}"));
    }
    

@Test
void shouldDisplayFailureAnalysisWhenHistoricalFailuresExist()
        throws Exception {

    Path databasePath = tempDir.resolve("failure-history.db");
    String dbUrl = "jdbc:sqlite:" + databasePath;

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
             exception_class, error_message, screenshot_path,
             execution_time)
            VALUES
            ('LoginTest', 'chrome', 'FAIL', 1200,
             'org.openqa.selenium.NoSuchElementException',
             'Element not found',
             'screenshots/login.png',
             '2026-12-18T10:00:00Z')
            """);

        statement.execute("""
            INSERT INTO test_executions
            (test_name, browser, status, duration_ms,
             exception_class, error_message, screenshot_path,
             execution_time)
            VALUES
            ('CheckoutTest', 'edge', 'FAIL', 2000,
             'org.openqa.selenium.TimeoutException',
             'Timed out waiting for element',
             'screenshots/checkout.png',
             '2026-12-18T11:00:00Z')
            """);
    }

    TestHistoryRepository repository =
            new TestHistoryRepository(dbUrl);

    TestHealthMetrics metrics = repository.getHealthMetrics();

    Path outputPath =
            tempDir.resolve("failure-dashboard.html");

    DashboardGenerator generator =
            new DashboardGenerator(repository, outputPath);

    generator.generateDashboard(metrics);

    String html = Files.readString(outputPath);

    assertTrue(html.contains("LoginTest"));
    assertTrue(html.contains("CheckoutTest"));

    assertTrue(html.contains("LOCATOR_FAILURE"));
    assertTrue(html.contains("TIMEOUT_FAILURE"));

    assertTrue(html.contains("Total Analyzed Failures"));
    assertTrue(html.contains("Failure Categories"));

    // Two historical failures
    assertTrue(html.contains(">2</div>"));

    // Two distinct failure categories
    assertTrue(html.contains("failureCategoryCounts = [1,1]"));

    // Both failure records should be displayed
    assertTrue(html.contains("LoginTest"));
    assertTrue(html.contains("CheckoutTest"));

    // Empty table message should not be generated
    assertFalse(html.contains("No historical failures found."));

    // Empty chart message exists in HTML but is hidden by JavaScript
    assertTrue(html.contains("failureChartEmptyState"));
    assertTrue(html.contains("failureChartEmptyState.style.display = 'none'"));

}

@Test
void shouldEscapeHtmlInFailureMessages() throws Exception {

    Path databasePath = tempDir.resolve("xss-history.db");
    String dbUrl = "jdbc:sqlite:" + databasePath;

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
        	     exception_class, error_message, screenshot_path,
        	     execution_time)
        	    VALUES
        	    ('SecurityTest', 'chrome', 'FAIL', 1000,
        	     'java.lang.RuntimeException',
        	     '<script>alert(''XSS'')</script>',
        	     'screenshots/security.png',
        	     '2026-12-18T12:00:00Z')
        	    """);
    }

    TestHistoryRepository repository =
            new TestHistoryRepository(dbUrl);

    TestHealthMetrics metrics = repository.getHealthMetrics();

    Path outputPath = tempDir.resolve("xss-dashboard.html");

    DashboardGenerator generator =
            new DashboardGenerator(repository, outputPath);

    generator.generateDashboard(metrics);

    String html = Files.readString(outputPath);

    assertTrue(html.contains("&lt;script&gt;"));
    assertTrue(html.contains("&lt;/script&gt;"));

    assertFalse(html.contains("<script>alert('XSS')</script>"));
}

}
