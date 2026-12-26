
package com.flakyagent.flaky_test_detection_agents;

import java.util.ArrayList;
import java.util.List;

public class FailureAnalysisService {

    private final TestHistoryRepository repository;
    private final FailureClassifier classifier;

    public FailureAnalysisService() {
        this(new TestHistoryRepository(), new FailureClassifier());
    }

    public FailureAnalysisService(
            TestHistoryRepository repository,
            FailureClassifier classifier) {

        if (repository == null || classifier == null) {
            throw new IllegalArgumentException(
                    "Repository and classifier cannot be null"
            );
        }

        this.repository = repository;
        this.classifier = classifier;
    }

    public List<FailureAnalysisResult> analyzeFailures() {

        List<TestExecution> failures =
                repository.getFailedExecutions();

        List<FailureAnalysisResult> results = new ArrayList<>();

        for (TestExecution execution : failures) {

            FailureClassifier.Classification classification =
                    classifier.classify(execution);

            FailureAnalysisResult result =
                    new FailureAnalysisResult(
                            execution.getTestName(),
                            execution.getBrowser(),
                            execution.getExceptionClass(),
                            execution.getErrorMessage(),
                            execution.getExecutionTime(),
                            execution.getScreenshotPath(),
                            classification.category(),
                            classification.explanation(),
                            classification.recommendation()
                    );

            results.add(result);
        }

        return results;
    }

public List<FailureAnalysisResult> analyzeLatestFailures() {

    List<TestExecution> failures =
            repository.getLatestFailedExecutions();

    List<FailureAnalysisResult> results = new ArrayList<>();

    for (TestExecution execution : failures) {

        FailureClassifier.Classification classification =
                classifier.classify(execution);

        FailureAnalysisResult result =
                new FailureAnalysisResult(
                        execution.getTestName(),
                        execution.getBrowser(),
                        execution.getExceptionClass(),
                        execution.getErrorMessage(),
                        execution.getExecutionTime(),
                        execution.getScreenshotPath(),
                        classification.category(),
                        classification.explanation(),
                        classification.recommendation()
                );

        results.add(result);
    }

    return results;
}

}
