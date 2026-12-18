
package com.flakyagent.flaky_test_detection_agents;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class FailureAnalysisServiceTest {

    private static class FakeTestHistoryRepository
            extends TestHistoryRepository {

        private final List<TestExecution> failures;

        FakeTestHistoryRepository(List<TestExecution> failures) {
            this.failures = failures;
        }

        @Override
        public List<TestExecution> getFailedExecutions() {
            return failures;
        }
    }

    @Test
    void shouldAnalyzeHistoricalFailures() {

        TestExecution execution = new TestExecution(
                "verifyLogin",
                "chrome",
                "FAIL",
                1500L,
                "NoSuchElementException",
                "Unable to locate element",
                "screenshots/login.png",
                "2026-12-18T10:00:00Z"
        );

        TestHistoryRepository repository =
                new FakeTestHistoryRepository(List.of(execution));

        FailureAnalysisService service =
                new FailureAnalysisService(
                        repository,
                        new FailureClassifier()
                );

        List<FailureAnalysisResult> results =
                service.analyzeFailures();

        assertEquals(1, results.size());

        FailureAnalysisResult result = results.get(0);

        assertEquals("verifyLogin", result.testName());
        assertEquals("chrome", result.browser());

        assertEquals(
                FailureClassifier.FailureCategory.LOCATOR_FAILURE,
                result.category()
        );

        assertEquals(
                "2026-12-18T10:00:00Z",
                result.executionTime()
        );

        assertNotNull(result.explanation());
        assertNotNull(result.recommendation());
    }

    @Test
    void shouldReturnEmptyListWhenNoFailuresExist() {

        TestHistoryRepository repository =
                new FakeTestHistoryRepository(List.of());

        FailureAnalysisService service =
                new FailureAnalysisService(
                        repository,
                        new FailureClassifier()
                );

        List<FailureAnalysisResult> results =
                service.analyzeFailures();

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldAnalyzeMultipleFailures() {

        List<TestExecution> failures = List.of(
                new TestExecution(
                        "verifyLogin",
                        "chrome",
                        "FAIL",
                        1500L,
                        "NoSuchElementException",
                        "Element not found",
                        null
                ),
                new TestExecution(
                        "verifyPayment",
                        "firefox",
                        "FAIL",
                        2000L,
                        "TimeoutException",
                        "Operation timed out",
                        null
                )
        );

        TestHistoryRepository repository =
                new FakeTestHistoryRepository(failures);

        FailureAnalysisService service =
                new FailureAnalysisService(
                        repository,
                        new FailureClassifier()
                );

        List<FailureAnalysisResult> results =
                service.analyzeFailures();

        assertEquals(2, results.size());

        assertEquals(
                FailureClassifier.FailureCategory.LOCATOR_FAILURE,
                results.get(0).category()
        );

        assertEquals(
                FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
                results.get(1).category()
        );
    }

    @Test
    void shouldRejectNullDependencies() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new FailureAnalysisService(
                        null,
                        new FailureClassifier()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new FailureAnalysisService(
                        new TestHistoryRepository(),
                        null
                )
        );
    }
}
