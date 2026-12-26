
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HistoricalAiFailureAnalysisServiceTest {

    @Test
    public void shouldRetrieveHistoricalFailuresWithoutAi()
            throws Exception {

        FailureAnalysisService ruleService =
                Mockito.mock(FailureAnalysisService.class);

        AiFailureAnalysisService aiService =
                Mockito.mock(AiFailureAnalysisService.class);

        FailureAnalysisResult failure = createFailure();

        Mockito.when(ruleService.analyzeFailures())
                .thenReturn(List.of(failure));

        HistoricalAiFailureAnalysisService service =
                new HistoricalAiFailureAnalysisService(
                        ruleService, aiService);

        List<FailureAnalysisResult> results =
                service.getHistoricalFailures();

        Assert.assertEquals(results.size(), 1);
        Assert.assertEquals(results.get(0).testName(), "LoginTest");

        Mockito.verify(aiService, Mockito.never())
                .analyze(Mockito.any());
    }

    @Test
    public void shouldAnalyzeSelectedFailureUsingAi()
            throws Exception {

        FailureAnalysisService ruleService =
                Mockito.mock(FailureAnalysisService.class);

        AiFailureAnalysisService aiService =
                Mockito.mock(AiFailureAnalysisService.class);

        FailureAnalysisResult failure = createFailure();

        AiFailureAnalysisResult expectedResult =
                new AiFailureAnalysisResult(
                        "LoginTest",
                        "chrome",
                        "TIMEOUT_FAILURE",
                        "Element was blocked by overlay",
                        "Overlay or delayed rendering",
                        "Wait for overlay to disappear",
                        "WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));",
                        "MEDIUM"
                );

        Mockito.when(ruleService.analyzeFailures())
                .thenReturn(List.of(failure));

        Mockito.when(aiService.analyze(failure))
                .thenReturn(expectedResult);

        HistoricalAiFailureAnalysisService service =
                new HistoricalAiFailureAnalysisService(
                        ruleService, aiService);

        AiFailureAnalysisResult result =
                service.analyzeFailureByIndex(0);

        Assert.assertEquals(
                result.likelyRootCause(),
                "Element was blocked by overlay");

        Assert.assertEquals(result.confidence(), "MEDIUM");

        Mockito.verify(aiService, Mockito.times(1))
                .analyze(failure);
    }

    @Test(expectedExceptions = IndexOutOfBoundsException.class)
    public void shouldRejectInvalidFailureIndex() throws Exception {

        FailureAnalysisService ruleService =
                Mockito.mock(FailureAnalysisService.class);

        AiFailureAnalysisService aiService =
                Mockito.mock(AiFailureAnalysisService.class);

        Mockito.when(ruleService.analyzeFailures())
                .thenReturn(List.of(createFailure()));

        HistoricalAiFailureAnalysisService service =
                new HistoricalAiFailureAnalysisService(
                        ruleService, aiService);

        service.analyzeFailureByIndex(5);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectNullDependencies() {

        new HistoricalAiFailureAnalysisService(null, null);
    }
    

	@Test
	public void shouldRetrieveLatestFailuresWithoutAi() throws Exception {
		
    FailureAnalysisService ruleService =
            Mockito.mock(FailureAnalysisService.class);

    AiFailureAnalysisService aiService =
            Mockito.mock(AiFailureAnalysisService.class);

    FailureAnalysisResult failure = createFailure();

    Mockito.when(ruleService.analyzeLatestFailures())
            .thenReturn(List.of(failure));

    HistoricalAiFailureAnalysisService service =
            new HistoricalAiFailureAnalysisService(
                    ruleService, aiService);

    List<FailureAnalysisResult> results =
            service.getLatestFailures();

    Assert.assertEquals(results.size(), 1);
    Assert.assertEquals(results.get(0).testName(), "LoginTest");

    Mockito.verify(aiService, Mockito.never())
            .analyze(Mockito.any());
}

@Test
public void shouldAnalyzeSelectedLatestFailureUsingAi()
        throws Exception {

    FailureAnalysisService ruleService =
            Mockito.mock(FailureAnalysisService.class);

    AiFailureAnalysisService aiService =
            Mockito.mock(AiFailureAnalysisService.class);

    FailureAnalysisResult failure = createFailure();

    AiFailureAnalysisResult expectedResult =
            new AiFailureAnalysisResult(
                    "LoginTest",
                    "chrome",
                    "TIMEOUT_FAILURE",
                    "Element was blocked",
                    "Overlay or delayed rendering",
                    "Wait for overlay to disappear",
                    "WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));",
                    "MEDIUM"
            );

    Mockito.when(ruleService.analyzeLatestFailures())
            .thenReturn(List.of(failure));

    Mockito.when(aiService.analyze(failure))
            .thenReturn(expectedResult);

    HistoricalAiFailureAnalysisService service =
            new HistoricalAiFailureAnalysisService(
                    ruleService, aiService);

    AiFailureAnalysisResult result =
            service.analyzeLatestFailureByIndex(0);

    Assert.assertEquals(result.likelyRootCause(), "Element was blocked");
    Assert.assertEquals(result.confidence(), "MEDIUM");

    Mockito.verify(aiService, Mockito.times(1))
            .analyze(failure);
}

@Test(expectedExceptions = IndexOutOfBoundsException.class)
public void shouldRejectInvalidLatestFailureIndex()
        throws Exception {

    FailureAnalysisService ruleService =
            Mockito.mock(FailureAnalysisService.class);

    AiFailureAnalysisService aiService =
            Mockito.mock(AiFailureAnalysisService.class);

    Mockito.when(ruleService.analyzeLatestFailures())
            .thenReturn(List.of(createFailure()));

    HistoricalAiFailureAnalysisService service =
            new HistoricalAiFailureAnalysisService(
                    ruleService, aiService);

    service.analyzeLatestFailureByIndex(5);
}

@Test
public void shouldNotCallAiWhenNoLatestFailuresExist()
        throws Exception {

    FailureAnalysisService ruleService =
            Mockito.mock(FailureAnalysisService.class);

    AiFailureAnalysisService aiService =
            Mockito.mock(AiFailureAnalysisService.class);

    Mockito.when(ruleService.analyzeLatestFailures())
            .thenReturn(List.of());

    HistoricalAiFailureAnalysisService service =
            new HistoricalAiFailureAnalysisService(
                    ruleService, aiService);

    Assert.assertTrue(service.getLatestFailures().isEmpty());

    Mockito.verify(aiService, Mockito.never())
            .analyze(Mockito.any());
}


    private FailureAnalysisResult createFailure() {

        return new FailureAnalysisResult(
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
    }
}
