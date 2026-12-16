
package com.flakyagent.flaky_test_detection_agents;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlakyDetectionIntegrationTest {

    private final FlakinessCalculator calculator =
            new FlakinessCalculator();

    @Test
    void shouldDetectMediumFlakiness() {

        int passed = 7;
        int failed = 3;

        double rate =
                calculator.calculateRate(passed, failed);

        String classification =
                calculator.classify(passed, failed);

        assertEquals(30.0, rate);
        assertEquals("MEDIUM", classification);
        assertTrue(calculator.isFlaky(passed, failed));
    }
}
