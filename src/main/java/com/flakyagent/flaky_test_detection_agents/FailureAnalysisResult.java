
package com.flakyagent.flaky_test_detection_agents;

public record FailureAnalysisResult(
        String testName,
        String browser,
        String exceptionClass,
        String errorMessage,
        String executionTime,
        String screenshotPath,
        FailureClassifier.FailureCategory category,
        String explanation,
        String recommendation
) {
}
