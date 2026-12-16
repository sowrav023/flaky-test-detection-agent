
package com.flakyagent.flaky_test_detection_agents;

public class FlakyTestSummary {

    private final String testName;
    private final String browser;

    private final int passed;
    private final int failed;
    private final int total;

    private final double flakinessRate;
    private final String classification;

    public FlakyTestSummary(
            String testName,
            String browser,
            int passed,
            int failed,
            double flakinessRate,
            String classification) {

        this.testName = testName;
        this.browser = browser;
        this.passed = passed;
        this.failed = failed;
        this.total = passed + failed;
        this.flakinessRate = flakinessRate;
        this.classification = classification;
    }

    public String getTestName() {
        return testName;
    }

    public String getBrowser() {
        return browser;
    }

    public int getPassed() {
        return passed;
    }

    public int getFailed() {
        return failed;
    }

    public int getTotal() {
        return total;
    }

    public double getFlakinessRate() {
        return flakinessRate;
    }

    public String getClassification() {
        return classification;
    }

    @Override
    public String toString() {

        return "Test: " + testName +
                " | Browser: " + browser +
                " | Passed: " + passed +
                " | Failed: " + failed +
                " | Total: " + total +
                " | Flakiness: " + flakinessRate + "%" +
                " | Classification: " + classification;
    }
}
