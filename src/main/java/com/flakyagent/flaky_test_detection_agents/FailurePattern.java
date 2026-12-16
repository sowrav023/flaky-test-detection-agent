
package com.flakyagent.flaky_test_detection_agents;

public class FailurePattern {

    private final int totalExecutions;
    private final int passed;
    private final int failed;
    private final int transitions;
    private final int consecutiveFailures;
    private final int recoveryCount;
    private final double failureRate;

    public FailurePattern(
            int totalExecutions,
            int passed,
            int failed,
            int transitions,
            int consecutiveFailures,
            int recoveryCount,
            double failureRate) {

        this.totalExecutions = totalExecutions;
        this.passed = passed;
        this.failed = failed;
        this.transitions = transitions;
        this.consecutiveFailures = consecutiveFailures;
        this.recoveryCount = recoveryCount;
        this.failureRate = failureRate;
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

    public int getTransitions() {
        return transitions;
    }

    public int getConsecutiveFailures() {
        return consecutiveFailures;
    }

    public int getRecoveryCount() {
        return recoveryCount;
    }

    public double getFailureRate() {
        return failureRate;
    }

    @Override
    public String toString() {
        return "FailurePattern{" +
                "totalExecutions=" + totalExecutions +
                ", passed=" + passed +
                ", failed=" + failed +
                ", transitions=" + transitions +
                ", consecutiveFailures=" + consecutiveFailures +
                ", recoveryCount=" + recoveryCount +
                ", failureRate=" + failureRate +
                '}';
    }
}
