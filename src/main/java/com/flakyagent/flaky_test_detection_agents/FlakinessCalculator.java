
package com.flakyagent.flaky_test_detection_agents;

public class FlakinessCalculator {

    private static final int MIN_EXECUTIONS = 5;

    public double calculateRate(int passed, int failed) {

        int total = passed + failed;

        if (total == 0) {
            return 0.0;
        }

        double rate = (double) failed / total * 100;

        return Math.round(rate * 100.0) / 100.0;
    }

    public String classify(int passed, int failed) {

        int total = passed + failed;

        if (total < MIN_EXECUTIONS) {
            return "INSUFFICIENT_DATA";
        }

        if (failed == 0) {
            return "STABLE";
        }

        if (passed == 0) {
            return "CONSISTENT_FAILURE";
        }

        double rate = calculateRate(passed, failed);

        if (rate <= 10) {
            return "LOW";
        } else if (rate <= 30) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    public boolean isFlaky(int passed, int failed) {

        String classification = classify(passed, failed);

        return classification.equals("LOW")
                || classification.equals("MEDIUM")
                || classification.equals("HIGH");
    }
}
