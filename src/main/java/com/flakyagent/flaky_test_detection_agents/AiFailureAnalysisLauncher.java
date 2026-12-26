
package com.flakyagent.flaky_test_detection_agents;

import java.util.List;
import java.util.Scanner;

public class AiFailureAnalysisLauncher {

    public static void main(String[] args) {

        HistoricalAiFailureAnalysisService service =
                new HistoricalAiFailureAnalysisService();

        try (Scanner scanner = new Scanner(System.in)) {

            List<FailureAnalysisResult> failures =
                    service.getHistoricalFailures();

            if (failures.isEmpty()) {
                System.out.println(
                        "No historical failures found in the database.");
                return;
            }

            System.out.println("\n===== HISTORICAL FAILURES =====");

            for (int i = 0; i < failures.size(); i++) {

                FailureAnalysisResult failure = failures.get(i);

                System.out.printf(
                        "%d. Test: %s | Browser: %s | Category: %s%n",
                        i,
                        failure.testName(),
                        failure.browser(),
                        failure.category()
                );
            }

            System.out.print(
                    "\nEnter failure number for AI analysis: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Enter a number.");
                return;
            }

            int selectedIndex = scanner.nextInt();

            AiFailureAnalysisResult result =
                    service.analyzeFailureByIndex(selectedIndex);

            System.out.println("\n===== AI FAILURE ANALYSIS =====");
            System.out.println("Test: " + result.testName());
            System.out.println("Browser: " + result.browser());
            System.out.println("Category: " + result.failureCategory());
            System.out.println("Likely root cause: " + result.likelyRootCause());
            System.out.println("Possible causes: " + result.possibleCauses());
            System.out.println("Recommended fix: " + result.recommendedFix());
            System.out.println("Suggested code: " + result.suggestedCode());
            System.out.println("Confidence: " + result.confidence());

        } catch (IndexOutOfBoundsException e) {
            System.out.println("Invalid failure selection: " + e.getMessage());

        } catch (Exception e) {
            System.err.println("AI analysis failed: " + e.getMessage());
        }
    }
}
