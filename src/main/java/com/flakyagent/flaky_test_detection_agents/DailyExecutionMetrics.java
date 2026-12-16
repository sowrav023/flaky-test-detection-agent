
package com.flakyagent.flaky_test_detection_agents;

public class DailyExecutionMetrics {

    private final String executionDate;
    private final int totalExecutions;
    private final int passed;
    private final int failed;
    private final int skipped;
    private final double passRate;
    private final double failureRate;

    public DailyExecutionMetrics(
            String executionDate,
            int totalExecutions,
            int passed,
            int failed,
            int skipped,
            double passRate,
            double failureRate) {

        this.executionDate = executionDate;
        this.totalExecutions = totalExecutions;
        this.passed = passed;
        this.failed = failed;
        this.skipped = skipped;
        this.passRate = passRate;
        this.failureRate = failureRate;
    }

    public String getExecutionDate() {
        return executionDate;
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
}
