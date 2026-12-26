
package com.flakyagent.flaky_test_detection_agents;

import com.flakyagent.flaky_test_detection_agents.FlakinessCalculator;

import com.flakyagent.flaky_test_detection_agents.FlakyTestSummary;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class TestHistoryRepository {

	private final String dbUrl;

	public TestHistoryRepository() {
	    this("jdbc:sqlite:reports/test-history.db");
	}

	public TestHistoryRepository(String dbUrl) {

	    if (dbUrl == null || dbUrl.isBlank()) {
	        throw new IllegalArgumentException("Database URL cannot be empty");
	    }

	    this.dbUrl = dbUrl;

	    try {
	        Class.forName("org.sqlite.JDBC");
	    } catch (ClassNotFoundException e) {
	        throw new IllegalStateException(
	                "SQLite JDBC driver could not be loaded", e);
	    }
	}
	private final FlakinessCalculator calculator = new FlakinessCalculator();

	public List<FlakyTestSummary> getTestSummaries() {

		List<FlakyTestSummary> summaries = new ArrayList<>();

		String sql = """
				SELECT
				    test_name,
				    browser,

				    SUM(CASE
				        WHEN status = 'PASS' THEN 1
				        ELSE 0
				    END) AS passed,

				    SUM(CASE
				        WHEN status = 'FAIL' THEN 1
				        ELSE 0
				    END) AS failed

				FROM test_executions

				WHERE status IN ('PASS', 'FAIL')

				GROUP BY test_name, browser

				ORDER BY test_name, browser
				""";

        try (Connection connection = DriverManager.getConnection(dbUrl);
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {

               while (result.next()) {

                   String testName = result.getString("test_name");
                   String browser = result.getString("browser");
				int passed = result.getInt("passed");

				int failed = result.getInt("failed");

				double rate = calculator.calculateRate(passed, failed);

				String classification = calculator.classify(passed, failed);

				FlakyTestSummary summary = new FlakyTestSummary(testName, browser, passed, failed, rate,
						classification);

				summaries.add(summary);
			}

		} catch (Exception e) {

			throw new RuntimeException("Unable to retrieve test history", e);
		}

		return summaries;
	}

	public Map<String, Map<String, List<String>>> getExecutionHistory() {

		Map<String, Map<String, List<String>>> history = new LinkedHashMap<>();

		String sql = """
				SELECT test_name, browser, status
				FROM test_executions
				WHERE status IN ('PASS', 'FAIL')
				ORDER BY id ASC
				""";

		try (Connection connection = DriverManager.getConnection(dbUrl);
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {

			while (result.next()) {

				String testName = result.getString("test_name");
				String browser = result.getString("browser");
				String status = result.getString("status");

				history.computeIfAbsent(testName, key -> new LinkedHashMap<>())
						.computeIfAbsent(browser, key -> new ArrayList<>()).add(status);
			}

		} catch (Exception e) {
			throw new RuntimeException("Unable to retrieve execution history", e);
		}

		return history;
	}

	public TestHealthMetrics getHealthMetrics() {

		int totalExecutions = 0;
		int passed = 0;
		int failed = 0;
		int skipped = 0;

		String sql = """
				SELECT
				    COUNT(*) AS total,
				    SUM(CASE WHEN status = 'PASS' THEN 1 ELSE 0 END) AS passed,
				    SUM(CASE WHEN status = 'FAIL' THEN 1 ELSE 0 END) AS failed,
				    SUM(CASE WHEN status = 'SKIP' THEN 1 ELSE 0 END) AS skipped
				FROM test_executions
				""";

		try (Connection connection = DriverManager.getConnection(dbUrl);
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {

			if (result.next()) {
				totalExecutions = result.getInt("total");
				passed = result.getInt("passed");
				failed = result.getInt("failed");
				skipped = result.getInt("skipped");
			}

		} catch (Exception e) {
			throw new RuntimeException("Unable to retrieve test health metrics", e);
		}

		int completedExecutions = passed + failed;

		double passRate = completedExecutions == 0 ? 0.0 : (passed * 100.0) / completedExecutions;

		double failureRate = completedExecutions == 0 ? 0.0 : (failed * 100.0) / completedExecutions;

		int flakyTests = 0;

		for (FlakyTestSummary summary : getTestSummaries()) {

			String classification = summary.getClassification();

			if ("LOW".equalsIgnoreCase(classification) || "MEDIUM".equalsIgnoreCase(classification)
					|| "HIGH".equalsIgnoreCase(classification)) {

				flakyTests++;
			}
		}

		return new TestHealthMetrics(totalExecutions, passed, failed, skipped, passRate, failureRate, flakyTests);
	}

	public List<BrowserHealthMetrics> getBrowserHealthMetrics() {

		List<BrowserHealthMetrics> browserMetrics = new ArrayList<>();

		String sql = """
				SELECT
				    COALESCE(browser, 'Unknown') AS browser,
				    COUNT(*) AS total,
				    SUM(CASE WHEN status = 'PASS' THEN 1 ELSE 0 END) AS passed,
				    SUM(CASE WHEN status = 'FAIL' THEN 1 ELSE 0 END) AS failed,
				    SUM(CASE WHEN status = 'SKIP' THEN 1 ELSE 0 END) AS skipped
				FROM test_executions
				GROUP BY browser
				ORDER BY browser
				""";

		try (Connection connection = DriverManager.getConnection(dbUrl);
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {

			while (result.next()) {

				String browser = result.getString("browser");
				int total = result.getInt("total");
				int passed = result.getInt("passed");
				int failed = result.getInt("failed");
				int skipped = result.getInt("skipped");

				int completed = passed + failed;

				double passRate = completed == 0 ? 0.0 : (passed * 100.0) / completed;

				BrowserHealthMetrics metrics = new BrowserHealthMetrics(browser, total, passed, failed, skipped,
						passRate);

				browserMetrics.add(metrics);
			}

		} catch (Exception e) {
			throw new RuntimeException("Unable to retrieve browser health metrics", e);
		}

		return browserMetrics;
	}

	public List<DailyExecutionMetrics> getDailyExecutionMetrics() {

		List<DailyExecutionMetrics> dailyMetrics = new ArrayList<>();

		String sql = """
				SELECT
				    DATE(execution_time) AS execution_date,

				    COUNT(*) AS total,

				    SUM(CASE WHEN status = 'PASS' THEN 1 ELSE 0 END) AS passed,

				    SUM(CASE WHEN status = 'FAIL' THEN 1 ELSE 0 END) AS failed,

				    SUM(CASE WHEN status = 'SKIP' THEN 1 ELSE 0 END) AS skipped

				FROM test_executions

				GROUP BY DATE(execution_time)

				ORDER BY execution_date ASC
				""";

		try (Connection connection = DriverManager.getConnection(dbUrl);
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {

			while (result.next()) {

				String date = result.getString("execution_date");

				int total = result.getInt("total");
				int passed = result.getInt("passed");
				int failed = result.getInt("failed");
				int skipped = result.getInt("skipped");

				int completed = passed + failed;

				double passRate = completed == 0 ? 0.0 : (passed * 100.0) / completed;

				double failureRate = completed == 0 ? 0.0 : (failed * 100.0) / completed;

				DailyExecutionMetrics metrics = new DailyExecutionMetrics(date, total, passed, failed, skipped,
						passRate, failureRate);

				dailyMetrics.add(metrics);
			}

		} catch (Exception e) {

			throw new RuntimeException("Unable to retrieve daily execution metrics", e);
		}

		return dailyMetrics;
	}


public List<TestExecution> getFailedExecutions() {

    List<TestExecution> failures = new ArrayList<>();

    String sql = """
            SELECT
                test_name,
                browser,
                status,
                duration_ms,
                exception_class,
                error_message,
                screenshot_path,
                execution_time
            FROM test_executions
            WHERE status = 'FAIL'
            ORDER BY id DESC
            """;

    try (Connection connection = DriverManager.getConnection(dbUrl);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()) {

        while (result.next()) {

        	TestExecution execution = new TestExecution(
        	        result.getString("test_name"),
        	        result.getString("browser"),
        	        result.getString("status"),
        	        result.getLong("duration_ms"),
        	        result.getString("exception_class"),
        	        result.getString("error_message"),
        	        result.getString("screenshot_path"),
        	        result.getString("execution_time")
        	);

            failures.add(execution);
        }

    } catch (Exception e) {
        throw new RuntimeException(
                "Unable to retrieve failed test executions", e);
    }

    return failures;
}


public List<TestExecution> getLatestFailedExecutions() {

    List<TestExecution> failures = new ArrayList<>();

    String sql = """
            SELECT
                test_name,
                browser,
                status,
                duration_ms,
                exception_class,
                error_message,
                screenshot_path,
                execution_time
            FROM (
                SELECT *,
                    ROW_NUMBER() OVER (
                        PARTITION BY test_name, browser
                        ORDER BY id DESC
                    ) AS row_num
                FROM test_executions
            )
            WHERE row_num = 1
              AND status = 'FAIL'
            ORDER BY id DESC
            """;

    try (Connection connection = DriverManager.getConnection(dbUrl);
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            TestExecution execution = new TestExecution(
                    result.getString("test_name"),
                    result.getString("browser"),
                    result.getString("status"),
                    result.getLong("duration_ms"),
                    result.getString("exception_class"),
                    result.getString("error_message"),
                    result.getString("screenshot_path"),
                    result.getString("execution_time")
            );

            failures.add(execution);
        }

    } catch (Exception e) {
        throw new RuntimeException(
                "Unable to retrieve latest failed test executions", e);
    }

    return failures;

}
    public int getRecoveredTestCount() {

        String sql = """
            SELECT COUNT(*)
            FROM (
                SELECT
                    test_name,
                    browser,
                    MAX(id) AS latest_id,
                    MAX(CASE WHEN status = 'FAIL' THEN 1 ELSE 0 END)
                        AS has_historical_failure
                FROM test_executions
                GROUP BY test_name, browser
            ) history
            JOIN test_executions latest
                ON latest.id = history.latest_id
            WHERE history.has_historical_failure = 1
              AND latest.status = 'PASS'
            """;

        try (Connection connection = DriverManager.getConnection(dbUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to retrieve recovered test count", e);
        }

        return 0;
    }
}
