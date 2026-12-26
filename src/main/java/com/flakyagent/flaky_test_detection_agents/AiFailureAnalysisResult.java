
package com.flakyagent.flaky_test_detection_agents;

public record AiFailureAnalysisResult(
        String testName,
        String browser,
        String failureCategory,
        String likelyRootCause,
        String possibleCauses,
        String recommendedFix,
        String suggestedCode,
        String confidence
) {}
