
package com.flakyagent.flaky_test_detection_agents;

public class BrowserHealthMetrics {

    private final String browser;
    private final int totalExecutions;
    private final int passed;
    private final int failed;
    private final int skipped;
    private final double passRate;

    public BrowserHealthMetrics(
            String browser,
            int totalExecutions,
            int passed,
            int failed,
            int skipped,
            double passRate) {

        this.browser = browser;
        this.totalExecutions = totalExecutions;
        this.passed = passed;
        this.failed = failed;
        this.skipped = skipped;
        this.passRate = passRate;
    }

    public String getBrowser() {
        return browser;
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
}
