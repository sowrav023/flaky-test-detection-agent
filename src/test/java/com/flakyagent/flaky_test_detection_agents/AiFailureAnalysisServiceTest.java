
package com.flakyagent.flaky_test_detection_agents;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AiFailureAnalysisServiceTest {

    @Test
    public void shouldGenerateAiFailureAnalysis() throws Exception {

        OllamaClient mockClient = Mockito.mock(OllamaClient.class);

        String mockResponse = """
                Likely root cause: Element was not clickable.
                Possible causes: Overlay or delayed rendering.
                Recommended fix: Wait until the overlay disappears.
                Suggested code: Use WebDriverWait.
                Confidence: MEDIUM
                """;

        Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
                .thenReturn(mockResponse);

        AiFailureAnalysisService service =
                new AiFailureAnalysisService(mockClient);

        FailureAnalysisResult failure =
                new FailureAnalysisResult(
                        "LoginTest",
                        "chrome",
                        "TimeoutException",
                        "Element was not clickable",
                        "2026-12-19T10:00:00Z",
                        null,
                        FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
                        "Element did not become clickable",
                        "Check element visibility"
                );

        AiFailureAnalysisResult result = service.analyze(failure);

        Assert.assertEquals(result.testName(), "LoginTest");
        Assert.assertEquals(result.browser(), "chrome");
        Assert.assertEquals(
                result.failureCategory(), "TIMEOUT_FAILURE");
        Assert.assertTrue(
                result.likelyRootCause().contains("not clickable"));
        Assert.assertEquals(result.confidence(), "MEDIUM");

        Mockito.verify(mockClient, Mockito.times(1))
                .generateAnalysis(Mockito.anyString());
    }

    @Test
    public void shouldHandleMissingAiFields() throws Exception {

        OllamaClient mockClient = Mockito.mock(OllamaClient.class);

        Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
                .thenReturn("Likely root cause: Unknown");

        AiFailureAnalysisService service =
                new AiFailureAnalysisService(mockClient);

        FailureAnalysisResult failure =
                new FailureAnalysisResult(
                        "PaymentTest",
                        "edge",
                        "TimeoutException",
                        "Wait timeout",
                        "2026-12-19T10:00:00Z",
                        null,
                        FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
                        "Timeout occurred",
                        "Check the wait condition"
                );

        AiFailureAnalysisResult result = service.analyze(failure);

        Assert.assertEquals(result.likelyRootCause(), "Unknown");
        Assert.assertEquals(
                result.recommendedFix(), "Not provided by AI");
        Assert.assertEquals(
                result.confidence(), "Not provided by AI");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectNullFailure() throws Exception {

        OllamaClient mockClient = Mockito.mock(OllamaClient.class);

        AiFailureAnalysisService service =
                new AiFailureAnalysisService(mockClient);

        service.analyze(null);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectNullOllamaClient() {

        new AiFailureAnalysisService(null);
    }
    

@Test
public void shouldPreserveMultilineSuggestedCode() throws Exception {

    OllamaClient mockClient = Mockito.mock(OllamaClient.class);

    String mockResponse = """
            Likely root cause: Element is not clickable.
            Possible causes: An overlay is blocking the element.
            Recommended fix: Wait for the overlay to disappear.
            Suggested code:
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement element = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("login")));
            element.click();
            Confidence: HIGH
            """;

    Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
            .thenReturn(mockResponse);

    AiFailureAnalysisService service =
            new AiFailureAnalysisService(mockClient);

    FailureAnalysisResult failure =
            new FailureAnalysisResult(
                    "LoginTest",
                    "chrome",
                    "TimeoutException",
                    "Element was not clickable",
                    "2026-12-19T10:00:00Z",
                    null,
                    FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
                    "Element did not become clickable",
                    "Check element visibility"
            );

    AiFailureAnalysisResult result = service.analyze(failure);

    Assert.assertTrue(
            result.suggestedCode().contains("WebDriverWait"));

    Assert.assertTrue(
            result.suggestedCode().contains("element.click()"));

    Assert.assertTrue(
            result.suggestedCode().contains("ExpectedConditions"));
}

@Test
public void shouldParseMarkdownHeadings() throws Exception {

    OllamaClient mockClient = Mockito.mock(OllamaClient.class);

    String mockResponse = """
            ### Root cause
            Element was not clickable.

            ### Possible causes
            An overlay may be blocking the element.

            ### Recommended fix
            Wait until the overlay disappears.

            ### Suggested Code
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.elementToBeClickable(By.id("login")));

            ### Confidence
            HIGH
            """;

    Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
            .thenReturn(mockResponse);

    AiFailureAnalysisService service =
            new AiFailureAnalysisService(mockClient);

    FailureAnalysisResult failure = new FailureAnalysisResult(
            "LoginTest", "chrome", "TimeoutException",
            "Element was not clickable", "2026-12-19T10:00:00Z",
            null, FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
            "Element did not become clickable", "Check visibility"
    );

    AiFailureAnalysisResult result = service.analyze(failure);

    Assert.assertTrue(result.likelyRootCause().contains("Element was not clickable"));
    Assert.assertTrue(result.possibleCauses().contains("overlay"));
    Assert.assertTrue(result.recommendedFix().contains("disappears"));
    Assert.assertTrue(result.suggestedCode().contains("WebDriverWait"));
    Assert.assertTrue(result.confidence().contains("HIGH"));
}

@Test
public void shouldParseMarkdownBoldFieldNames() throws Exception {

    OllamaClient mockClient = Mockito.mock(OllamaClient.class);

    String mockResponse = """
            **Likely root cause:** Element was not visible.
            **Possible causes:** Delayed page rendering.
            **Recommended fix:** Wait for visibility.
            **Suggested code:** Use WebDriverWait.
            **Confidence:** MEDIUM
            """;

    Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
            .thenReturn(mockResponse);

    AiFailureAnalysisService service =
            new AiFailureAnalysisService(mockClient);

    FailureAnalysisResult failure = new FailureAnalysisResult(
            "LoginTest", "chrome", "TimeoutException",
            "Element not visible", "2026-12-19T10:00:00Z",
            null, FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
            "Visibility timeout", "Check visibility"
    );

    AiFailureAnalysisResult result = service.analyze(failure);

    Assert.assertTrue(result.likelyRootCause().contains("not visible"));
    Assert.assertTrue(result.confidence().contains("MEDIUM"));
}

@Test
public void shouldParseRootCauseAlias() throws Exception {

    OllamaClient mockClient = Mockito.mock(OllamaClient.class);

    String mockResponse = """
            Root cause: The element was not found.
            Possible causes: Incorrect locator.
            Recommended fix: Verify the locator.
            Suggested code: Use By.id().
            Confidence: LOW
            """;

    Mockito.when(mockClient.generateAnalysis(Mockito.anyString()))
            .thenReturn(mockResponse);

    AiFailureAnalysisService service =
            new AiFailureAnalysisService(mockClient);

    FailureAnalysisResult failure = new FailureAnalysisResult(
            "LoginTest", "chrome", "TimeoutException",
            "Element not found", "2026-12-19T10:00:00Z",
            null, FailureClassifier.FailureCategory.TIMEOUT_FAILURE,
            "Element lookup failed", "Verify locator"
    );

    AiFailureAnalysisResult result = service.analyze(failure);

    Assert.assertTrue(result.likelyRootCause().contains("not found"));
    Assert.assertTrue(result.confidence().contains("LOW"));
}


}
