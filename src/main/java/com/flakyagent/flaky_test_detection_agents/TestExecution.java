
package com.flakyagent.flaky_test_detection_agents;

import java.time.Instant;

public class TestExecution {

    private String testName;
    private String browser;
    private String status;
    private long duration;
    private String exceptionClass;
    private String errorMessage;
    private String screenshotPath;
    private String executionTime;

    // Original constructor: preserves existing code
    public TestExecution(
            String testName,
            String browser,
            String status,
            long duration,
            String exceptionClass,
            String errorMessage,
            String screenshotPath) {

        this(
                testName,
                browser,
                status,
                duration,
                exceptionClass,
                errorMessage,
                screenshotPath,
                Instant.now().toString()
        );
    }

    // New constructor: supports historical timestamps
    public TestExecution(
            String testName,
            String browser,
            String status,
            long duration,
            String exceptionClass,
            String errorMessage,
            String screenshotPath,
            String executionTime) {

        this.testName = testName;
        this.browser = browser;
        this.status = status;
        this.duration = duration;
        this.exceptionClass = exceptionClass;
        this.errorMessage = errorMessage;
        this.screenshotPath = screenshotPath;
        this.executionTime = executionTime;
    }

    public String getTestName() {
        return testName;
    }

    public String getBrowser() {
        return browser;
    }

    public String getStatus() {
        return status;
    }

    public long getDuration() {
        return duration;
    }

    public String getExceptionClass() {
        return exceptionClass;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getScreenshotPath() {
        return screenshotPath;
    }

    public String getExecutionTime() {
        return executionTime;
    }
}
