
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;

public class HistoricalAiFailureAnalysisService {

    private final FailureAnalysisService failureAnalysisService;
    private final AiFailureAnalysisService aiFailureAnalysisService;

    public HistoricalAiFailureAnalysisService() {
        this(
                new FailureAnalysisService(),
                new AiFailureAnalysisService()
        );
    }

    public HistoricalAiFailureAnalysisService(
            FailureAnalysisService failureAnalysisService,
            AiFailureAnalysisService aiFailureAnalysisService) {

        if (failureAnalysisService == null
                || aiFailureAnalysisService == null) {
            throw new IllegalArgumentException(
                    "Analysis services cannot be null"
            );
        }

        this.failureAnalysisService = failureAnalysisService;
        this.aiFailureAnalysisService = aiFailureAnalysisService;
    }

    // Retrieve all historical failures
    public List<FailureAnalysisResult> getHistoricalFailures() {
        return failureAnalysisService.analyzeFailures();
    }

    // Analyze a selected historical failure
    public AiFailureAnalysisResult analyzeFailureByIndex(int index)
            throws Exception {

        List<FailureAnalysisResult> failures =
                getHistoricalFailures();

        if (index < 0 || index >= failures.size()) {
            throw new IndexOutOfBoundsException(
                    "Invalid failure index: " + index
                            + ". Available failures: " + failures.size()
            );
        }

        FailureAnalysisResult selectedFailure = failures.get(index);

        return aiFailureAnalysisService.analyze(selectedFailure);
    }

    // Retrieve only latest unresolved failures
    public List<FailureAnalysisResult> getLatestFailures() {
        return failureAnalysisService.analyzeLatestFailures();
    }

    // Analyze a selected latest unresolved failure
    public AiFailureAnalysisResult analyzeLatestFailureByIndex(int index)
            throws Exception {

        List<FailureAnalysisResult> failures = getLatestFailures();

        if (index < 0 || index >= failures.size()) {
            throw new IndexOutOfBoundsException(
                    "Invalid latest failure index: " + index
                            + ". Available latest failures: " + failures.size()
            );
        }

        FailureAnalysisResult selectedFailure = failures.get(index);

        return aiFailureAnalysisService.analyze(selectedFailure);
    }
}
