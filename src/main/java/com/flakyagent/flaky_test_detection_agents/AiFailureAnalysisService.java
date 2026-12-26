
package com.flakyagent.flaky_test_detection_agents;

public class AiFailureAnalysisService {

    private final OllamaClient ollamaClient;

    public AiFailureAnalysisService() {
        this(new OllamaClient());
    }

    public AiFailureAnalysisService(OllamaClient ollamaClient) {
        if (ollamaClient == null) {
            throw new IllegalArgumentException(
                    "OllamaClient cannot be null");
        }
        this.ollamaClient = ollamaClient;
    }

    public AiFailureAnalysisResult analyze(
            FailureAnalysisResult failure) throws Exception {

        if (failure == null) {
            throw new IllegalArgumentException(
                    "Failure analysis result cannot be null");
        }

        String prompt = buildPrompt(failure);
        String aiResponse = ollamaClient.generateAnalysis(prompt);


        return parseResponse(failure, aiResponse);
    }

    private String buildPrompt(FailureAnalysisResult failure) {

        return """
                You are an expert QA automation failure analyst.

                Analyze this Selenium automation failure.

                Test name: %s
                Browser: %s
                Exception: %s
                Error message: %s
                Rule-based category: %s
                Rule-based explanation: %s
                Existing recommendation: %s

                Return exactly these five fields:

                Likely root cause: ...
                Possible causes: ...
                Recommended fix: ...
                Suggested code: ...
                Confidence: LOW, MEDIUM, or HIGH

                Do not invent facts.
                Distinguish evidence from hypotheses.
                If evidence is insufficient, say so.
                Keep code relevant to Selenium Java.
                """.formatted(
                failure.testName(),
                failure.browser(),
                failure.exceptionClass(),
                failure.errorMessage(),
                failure.category(),
                failure.explanation(),
                failure.recommendation()
        );
    }

    private AiFailureAnalysisResult parseResponse(
            FailureAnalysisResult failure,
            String response) {

        return new AiFailureAnalysisResult(
                failure.testName(),
                failure.browser(),
                failure.category().name(),
                extractField(response, "Likely root cause"),
                extractField(response, "Possible causes"),
                extractField(response, "Recommended fix"),
                extractField(response, "Suggested code"),
                extractField(response, "Confidence")
        );
    }


private String extractField(String response, String field) {

    String[] fields = {
            "Likely root cause",
            "Root cause",
            "Possible causes",
            "Recommended fix",
            "Suggested code",
            "Confidence"
    };

    String target = field.replace(":", "").trim();
    StringBuilder value = new StringBuilder();
    boolean capturing = false;

    for (String line : response.split("\\R")) {

        String normalized = line.trim()
                .replaceAll("^#{1,6}\\s*", "")
                .replaceAll("^\\*\\*(.*?)\\*\\*$", "$1")
                .replaceAll("^__(.*?)__$", "$1")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
                .trim();

        int colonIndex = normalized.indexOf(':');

        String label = colonIndex >= 0
                ? normalized.substring(0, colonIndex).trim()
                : normalized;

        boolean isTarget =
                label.equalsIgnoreCase(target)
                || (target.equalsIgnoreCase("Likely root cause")
                && label.equalsIgnoreCase("Root cause"));

        if (!capturing && isTarget) {
            capturing = true;

            if (colonIndex >= 0) {
                value.append(normalized.substring(colonIndex + 1).trim());
            }

            continue;
        }

        if (capturing) {

            boolean nextField = false;

            for (String next : fields) {
                if (label.equalsIgnoreCase(next)) {
                    nextField = true;
                    break;
                }
            }

            if (nextField) {
                break;
            }

            if (!value.isEmpty()) {
                value.append("\n");
            }

            value.append(line.trim());
        }
    }

    String extracted = value.toString().trim();

    return extracted.isEmpty()
            ? "Not provided by AI"
            : extracted;
}
}