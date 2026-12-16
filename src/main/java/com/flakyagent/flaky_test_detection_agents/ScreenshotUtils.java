package com.flakyagent.flaky_test_detection_agents;

import com.flakyagent.flaky_test_detection_agents.DriverFactory;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ScreenshotUtils {

    public static String captureScreenshot(String testName) {

        WebDriver driver = DriverFactory.getDriver();

        if (driver == null) {
            return null;
        }

        try {
            Path directory = Path.of("screenshots");

            Files.createDirectories(directory);

            String safeName = testName.replaceAll(
                    "[^a-zA-Z0-9-_]", "_"
            );

            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            Path destination = directory.resolve(
                    safeName + "_" + System.currentTimeMillis()
                            + ".png"
            );

            Files.copy(
                    source.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return destination.toAbsolutePath().toString();

        } catch (Exception e) {
            System.err.println(
                    "Screenshot capture failed: " +
                    e.getMessage()
            );

            return null;
        }
    }
}
