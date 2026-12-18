
package com.flakyagent.flaky_test_detection_agents;

import java.util.Locale;

public class FailureClassifier {

    public enum FailureCategory {
        LOCATOR_FAILURE,
        TIMEOUT_FAILURE,
        NETWORK_FAILURE,
        ASSERTION_FAILURE,
        BROWSER_FAILURE,
        APPLICATION_FAILURE,
        UNKNOWN_FAILURE
    }

    public record Classification(
            FailureCategory category,
            String explanation,
            String recommendation) {
    }

    public Classification classify(
            String exceptionClass,
            String errorMessage) {

        String exception = exceptionClass == null
                ? ""
                : exceptionClass.toLowerCase(Locale.ROOT);

        String message = errorMessage == null
                ? ""
                : errorMessage.toLowerCase(Locale.ROOT);

        // 1. Browser and driver failures
        if (exception.contains("sessionnotcreated")
                || exception.contains("nosuchdriver")
                || exception.contains("invalidsession")
                || message.contains("chrome instance exited")
                || message.contains("browser failed to start")) {

            return new Classification(
                    FailureCategory.BROWSER_FAILURE,
                    "Browser or WebDriver session could not be initialized.",
                    "Check browser installation, driver compatibility and CI configuration."
            );
        }

        // 2. Network failures
        if (exception.contains("connectexception")
                || exception.contains("socketexception")
                || exception.contains("unknownhost")
                || exception.contains("connectionrefused")
                || message.contains("connection refused")
                || message.contains("unknown host")) {

            return new Classification(
                    FailureCategory.NETWORK_FAILURE,
                    "Network connectivity or connection establishment failed.",
                    "Check network availability, server connectivity and endpoint configuration."
            );
        }

        // 3. Locator failures
        if (exception.contains("nosuchelement")
                || exception.contains("staleelement")
                || exception.contains("invalidselector")
                || exception.contains("elementnotinteractable")) {

            return new Classification(
                    FailureCategory.LOCATOR_FAILURE,
                    "The requested element could not be located or interacted with.",
                    "Verify XPath or CSS selectors, element visibility and page synchronization."
            );
        }

        // 4. Timeout failures
        if (exception.contains("timeoutexception")
                || exception.contains("script timeout")
                || message.contains("timed out")) {

            return new Classification(
                    FailureCategory.TIMEOUT_FAILURE,
                    "An operation did not complete within the configured timeout.",
                    "Review explicit waits, page loading and application response times."
            );
        }

        // 5. Assertion failures
        if (exception.contains("assertionerror")
                || exception.contains("assertionfailederror")) {

            return new Classification(
                    FailureCategory.ASSERTION_FAILURE,
                    "Actual test results did not match expected results.",
                    "Compare expected and actual values and investigate application behavior."
            );
        }

        // 6. Application failures
        if (exception.contains("illegalstateexception")
                || exception.contains("nullpointerexception")
                || exception.contains("runtimeexception")
                || exception.contains("applicationexception")) {

            return new Classification(
                    FailureCategory.APPLICATION_FAILURE,
                    "An application or test execution error occurred.",
                    "Inspect the stack trace, application logs and test implementation."
            );
        }

        // 7. Unknown failures
        return new Classification(
                FailureCategory.UNKNOWN_FAILURE,
                "The failure could not be classified using existing rules.",
                "Inspect the complete exception message and stack trace."
        );
    }

    public Classification classify(TestExecution execution) {

        if (execution == null) {
            throw new IllegalArgumentException(
                    "TestExecution cannot be null"
            );
        }

        return classify(
                execution.getExceptionClass(),
                execution.getErrorMessage()
        );
    }
}
