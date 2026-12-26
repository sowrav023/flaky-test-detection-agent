package com.flakyagent.flaky_test_detection_agents;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CiFailureSummaryService {

    private final TestHistoryRepository repository;
    private final FailureAnalysisService failureAnalysisService;

    public CiFailureSummaryService(TestHistoryRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "TestHistoryRepository cannot be null");
        }

        this.repository = repository;
        this.failureAnalysisService =
                new FailureAnalysisService(repository, new FailureClassifier());
    }

    public Map<String, Object> generateSummary() {

        List<TestExecution> historicalFailures =
                repository.getFailedExecutions();

        List<TestExecution> unresolvedFailures =
                repository.getLatestFailedExecutions();

        int recoveredTests = repository.getRecoveredTestCount();

        Map<String, Integer> failureBreakdown = new LinkedHashMap<>();

        failureAnalysisService.analyzeFailures()
                .forEach(failure -> failureBreakdown.merge(
                        failure.category().name(), 1, Integer::sum));

        String healthStatus = unresolvedFailures.isEmpty()
                ? "HEALTHY"
                : "UNRESOLVED_FAILURES";

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("historicalFailures", historicalFailures.size());
        summary.put("unresolvedFailures", unresolvedFailures.size());
        summary.put("recoveredTests", recoveredTests);
        summary.put("failureBreakdown", failureBreakdown);
        summary.put("healthStatus", healthStatus);

        return summary;
    }
}