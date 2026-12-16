package com.flakyagent.flaky_test_detection_agents;

import org.testng.ITestListener;
	import org.testng.ITestResult;

	public class TestExecutionListener implements ITestListener {

	    private final TestResultRepository repository =
	            new TestResultRepository();

	    @Override
	    public void onTestStart(ITestResult result) {

	        System.out.println(
	                "\n[AGENT] Test started: " +
	                result.getName()
	        );
	    }

	    @Override
	    public void onTestSuccess(ITestResult result) {
	        recordResult(result, "PASS");
	    }

	    @Override
	    public void onTestFailure(ITestResult result) {
	        recordResult(result, "FAIL");
	    }

	    @Override
	    public void onTestSkipped(ITestResult result) {
	        recordResult(result, "SKIP");
	    }

	    private void recordResult(
	            ITestResult result,
	            String status) {

	        long duration =
	                Math.max(0, result.getEndMillis()
	                        - result.getStartMillis());

	        Throwable error = result.getThrowable();

	        String exceptionClass =
	                error == null ? null :
	                error.getClass().getSimpleName();

	        String errorMessage =
	                error == null ? null :
	                error.getMessage();

	        if (errorMessage != null &&
	                errorMessage.length() > 2000) {
	            errorMessage = errorMessage.substring(0, 2000);
	        }

	        String screenshotPath =
	                (String) result.getAttribute("screenshotPath");

	        TestExecution execution = new TestExecution(
	                result.getMethod().getQualifiedName(),
	                ConfigReader.getBrowser(),
	                status,
	                duration,
	                exceptionClass,
	                errorMessage,
	                screenshotPath
	        );

	        repository.saveExecution(execution);

	        System.out.println(
	                "[AGENT] " + status +
	                " | " + result.getName() +
	                " | " + duration + " ms"
	        );
	    }
	}
