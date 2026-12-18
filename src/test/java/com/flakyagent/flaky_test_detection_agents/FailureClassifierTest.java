
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FailureClassifierTest {

    private final FailureClassifier classifier =
            new FailureClassifier();

    @Test
    void shouldClassifyLocatorFailure() {

        var result = classifier.classify(
                "org.openqa.selenium.NoSuchElementException",
                "Unable to locate element"
        );

        assertEquals(
                FailureClassifier.FailureCategory.LOCATOR_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyTimeoutFailure() {

        var result = classifier.classify(
                "org.openqa.selenium.TimeoutException",
                "Element timed out"
        );

        assertEquals(
                FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyNetworkFailure() {

        var result = classifier.classify(
                "java.net.ConnectException",
                "Connection refused"
        );

        assertEquals(
                FailureClassifier.FailureCategory.NETWORK_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyAssertionFailure() {

        var result = classifier.classify(
                "java.lang.AssertionError",
                "Expected 200 but received 500"
        );

        assertEquals(
                FailureClassifier.FailureCategory.ASSERTION_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyBrowserFailure() {

        var result = classifier.classify(
                "org.openqa.selenium.SessionNotCreatedException",
                "Chrome instance exited"
        );

        assertEquals(
                FailureClassifier.FailureCategory.BROWSER_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyApplicationFailure() {

        var result = classifier.classify(
                "java.lang.NullPointerException",
                "Unexpected null value"
        );

        assertEquals(
                FailureClassifier.FailureCategory.APPLICATION_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldClassifyUnknownFailure() {

        var result = classifier.classify(
                "com.example.CustomException",
                "Unexpected error"
        );

        assertEquals(
                FailureClassifier.FailureCategory.UNKNOWN_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldHandleNullExceptionAndMessage() {

        var result = classifier.classify(null, null);

        assertEquals(
                FailureClassifier.FailureCategory.UNKNOWN_FAILURE,
                result.category()
        );
    }

    @Test
    void shouldRejectNullExecution() {

        assertThrows(
                IllegalArgumentException.class,
                () -> classifier.classify(
                        (TestExecution) null
                )
        );
    }
}
