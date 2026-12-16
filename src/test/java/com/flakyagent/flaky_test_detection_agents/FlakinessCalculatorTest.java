
package com.flakyagent.flaky_test_detection_agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class FlakinessCalculatorTest {

    private final FlakinessCalculator calculator =
            new FlakinessCalculator();

    @Test
    void shouldIdentifyStableTest() {
        assertEquals("STABLE",
                calculator.classify(10, 0));
    }

    @Test
    void shouldIdentifyLowFlakiness() {
        assertEquals("LOW",
                calculator.classify(9, 1));
    }

    @Test
    void shouldIdentifyMediumFlakiness() {
        assertEquals("MEDIUM",
                calculator.classify(7, 3));
    }

    @Test
    void shouldIdentifyHighFlakiness() {
        assertEquals("HIGH",
                calculator.classify(5, 5));
    }

    @Test
    void shouldIdentifyConsistentFailure() {
        assertEquals("CONSISTENT_FAILURE",
                calculator.classify(0, 10));
    }

    @Test
    void shouldIdentifyInsufficientData() {
        assertEquals("INSUFFICIENT_DATA",
                calculator.classify(3, 1));
    }
}
