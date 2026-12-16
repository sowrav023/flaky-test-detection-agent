
package com.flakyagent.flaky_test_detection_agents;

public class TestHealthMetrics {

    private final int totalExecutions;
    private final int passed;
    private final int failed;
    private final int skipped;
    private final double passRate;
    private final double failureRate;
    private final int flakyTests;

    public TestHealthMetrics(
            int totalExecutions,
            int passed,
            int failed,
            int skipped,
            double passRate,
            double failureRate,
            int flakyTests) {

        this.totalExecutions = totalExecutions;
        this.passed = passed;
        this.failed = failed;
        this.skipped = skipped;
        this.passRate = passRate;
        this.failureRate = failureRate;
        this.flakyTests = flakyTests;
    }

    public int getTotalExecutions() {
        return totalExecutions;
    }

    public int getPassed() {
        return passed;
    }

    public int getFailed() {
        return failed;
    }

    public int getSkipped() {
        return skipped;
    }

    public double getPassRate() {
        return passRate;
    }

    public double getFailureRate() {
        return failureRate;
    }

    public int getFlakyTests() {
        return flakyTests;
    }
}
