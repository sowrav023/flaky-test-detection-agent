package com.flakyagent.flaky_test_detection_agents;

public class ConfigReader {

    public static String getBrowser() {

        String browser = System.getProperty(
                "browser", "chrome"
        );

        return browser.toLowerCase().trim();
    }

    public static String getBaseUrl() {
        return System.getProperty(
                "baseUrl",
                "https://www.selenium.dev/"
        );
    }
}
