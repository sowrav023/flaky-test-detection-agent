package com.flakyagent.flaky_test_detection_agents;


import com.flakyagent.flaky_test_detection_agents.BaseTest;

import com.flakyagent.flaky_test_detection_agents.ConfigReader;

import org.testng.annotations.Listeners;

import com.flakyagent.flaky_test_detection_agents.TestExecutionListener;
import org.testng.Assert;
import org.testng.annotations.Test;

@Listeners(TestExecutionListener.class)
public class HomePageTest extends BaseTest {

    @Test
    public void verifyHomePageTitle() {

        driver.get(ConfigReader.getBaseUrl());

        String actualTitle = driver.getTitle();

        System.out.println(
                "Page title: " + actualTitle
        );

        Assert.assertTrue(
                actualTitle.toLowerCase().contains("selenium"),
                "Home page title is incorrect"
        );
    }

    @Test
    public void verifyHomePageUrl() {

        driver.get(ConfigReader.getBaseUrl());

        String actualUrl = driver.getCurrentUrl();

        Assert.assertTrue(
                actualUrl.contains("selenium.dev"),
                "Incorrect home page URL"
        );
    }
}
