
package com.flakyagent.flaky_test_detection_agents;

import com.flakyagent.flaky_test_detection_agents.ConfigReader;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;

import java.time.Duration;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER =
            new ThreadLocal<>();

    public static WebDriver createDriver() {

        String browser = ConfigReader.getBrowser();

        WebDriver driver;

        switch (browser.toLowerCase()) {

            case "chrome":

                WebDriverManager.chromedriver().setup();

                ChromeOptions options = new ChromeOptions();

                if (System.getenv("CI") != null) {

                    options.addArguments("--headless=new");
                    options.addArguments("--no-sandbox");
                    options.addArguments("--disable-dev-shm-usage");
                    options.addArguments("--window-size=1920,1080");
                }

                driver = new ChromeDriver(options);

                break;

            case "firefox":

                WebDriverManager.firefoxdriver().setup();

                driver = new FirefoxDriver();

                break;

            case "edge":

                WebDriverManager.edgedriver().setup();

                driver = new EdgeDriver();

                break;

            default:

                throw new IllegalArgumentException(
                        "Unsupported browser: " + browser
                );
        }

        DRIVER.set(driver);

        if (System.getenv("CI") == null) {
            driver.manage().window().maximize();
        }

        driver.manage().timeouts()
                .implicitlyWait(Duration.ZERO);

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        return driver;
    }

    public static WebDriver getDriver() {

        return DRIVER.get();
    }

    public static void quitDriver() {

        WebDriver driver = DRIVER.get();

        try {

            if (driver != null) {
                driver.quit();
            }

        } finally {

            DRIVER.remove();
        }
    }
}
