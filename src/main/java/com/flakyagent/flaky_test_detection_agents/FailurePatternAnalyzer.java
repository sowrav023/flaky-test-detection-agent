
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;
import java.util.Objects;

public class FailurePatternAnalyzer {

    public FailurePattern analyze(List<String> statuses) {

        Objects.requireNonNull(statuses, "Statuses cannot be null");

        int passed = 0;
        int failed = 0;
        int transitions = 0;
        int currentFailureStreak = 0;
        int maxFailureStreak = 0;
        int recoveryCount = 0;

        String previousStatus = null;

        for (String status : statuses) {

            if (status == null) {
                continue;
            }

            String currentStatus = status.trim().toUpperCase();

            if (currentStatus.equals("PASS")) {
                passed++;

                if (currentFailureStreak > 0) {
                    recoveryCount++;
                }

                currentFailureStreak = 0;

            } else if (currentStatus.equals("FAIL")) {
                failed++;
                currentFailureStreak++;

                maxFailureStreak = Math.max(
                        maxFailureStreak,
                        currentFailureStreak
                );

            } else {
                continue;
            }

            if (previousStatus != null &&
                    !previousStatus.equals(currentStatus)) {
                transitions++;
            }

            previousStatus = currentStatus;
        }

        int total = passed + failed;

        double failureRate = total == 0
                ? 0.0
                : (double) failed / total * 100.0;

        failureRate = Math.round(failureRate * 100.0) / 100.0;

        return new FailurePattern(
                total,
                passed,
                failed,
                transitions,
                maxFailureStreak,
                recoveryCount,
                failureRate
        );
    }
}
