
package com.flakyagent.flaky_test_detection_agents;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class OllamaClientTest {

    @Test
    public void shouldGenerateAiFailureAnalysis() throws Exception {

        boolean ollamaEnabled = Boolean.parseBoolean(
                System.getProperty("ollama.integration.enabled", "false"));

        if (!ollamaEnabled) {
            throw new SkipException(
                    "Ollama integration test disabled. "
                    + "Enable with -Dollama.integration.enabled=true");
        }

        OllamaClient client = new OllamaClient();

        String prompt = """
                You are a QA automation failure analysis assistant.

                Analyze this Selenium Java exception:

                Exception: org.openqa.selenium.TimeoutException

                Error: Expected condition failed:
                waiting for element to be clickable.

                Provide:
                1. Likely root cause
                2. Possible reasons
                3. Recommended fix
                4. Example Java Selenium code

                Clearly distinguish confirmed evidence from possible causes.
                """;

        String result = client.generateAnalysis(prompt);

        System.out.println("\n========== AI FAILURE ANALYSIS ==========");
        System.out.println(result);
        System.out.println("=========================================");

        Assert.assertNotNull(result);
        Assert.assertFalse(result.isBlank());
        Assert.assertTrue(
                result.length() > 50,
                "AI response is unexpectedly short");
    }
}
