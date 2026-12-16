package com.flakyagent.flaky_test_detection_agents;

import com.flakyagent.flaky_test_detection_agents.ConfigReader;
import com.flakyagent.flaky_test_detection_agents.DriverFactory;
import com.flakyagent.flaky_test_detection_agents.ScreenshotUtils;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {

        System.out.println(
                "Starting browser: " +
                ConfigReader.getBrowser()
        );

        driver = DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        try {
            if (result.getStatus() == ITestResult.FAILURE) {

                String screenshot =
                        ScreenshotUtils.captureScreenshot(
                                result.getName()
                        );

                result.setAttribute(
                        "screenshotPath", screenshot
                );
            }

        } finally {
            DriverFactory.quitDriver();
        }
    }
}
