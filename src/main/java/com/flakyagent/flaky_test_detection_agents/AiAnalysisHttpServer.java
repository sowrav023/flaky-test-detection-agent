
package com.flakyagent.flaky_test_detection_agents;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class AiAnalysisHttpServer {

    private static final int PORT = 8080;

    private final HistoricalAiFailureAnalysisService analysisService;
    private HttpServer server;

    public AiAnalysisHttpServer(
            HistoricalAiFailureAnalysisService analysisService) {

        if (analysisService == null) {
            throw new IllegalArgumentException(
                    "Analysis service cannot be null");
        }

        this.analysisService = analysisService;
    }

    public void start() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", PORT), 0);

        server.createContext("/api/health", this::handleHealth);
        server.createContext("/api/analyze", this::handleAnalyze);
        server.createContext("/api/analyze/latest",
                this::handleAnalyzeLatest);

        server.setExecutor(null);
        server.start();

        System.out.println(
                "AI Analysis HTTP Server running at http://127.0.0.1:"
                        + PORT);
    }

    private void handleHealth(HttpExchange exchange)
            throws IOException {

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 204, "");
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
            return;
        }

        sendResponse(exchange, 200,
                "{\"status\":\"running\"}");
    }

    // Historical failure analysis
    private void handleAnalyze(HttpExchange exchange)
            throws IOException {

        if ("/api/analyze/latest".equals(exchange.getRequestURI().getPath())) {
            sendResponse(exchange, 404,
                    "{\"error\":\"Not found\"}");
            return;
        }

        handleAnalysisRequest(exchange, false);
    }

    // Latest unresolved failure analysis
    private void handleAnalyzeLatest(HttpExchange exchange)
            throws IOException {

        if (!"/api/analyze/latest".equals(
                exchange.getRequestURI().getPath())) {

            sendResponse(exchange, 404,
                    "{\"error\":\"Not found\"}");
            return;
        }

        handleAnalysisRequest(exchange, true);
    }

    private void handleAnalysisRequest(
            HttpExchange exchange,
            boolean latestOnly) throws IOException {

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 204, "");
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {

            String requestBody = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);

            int index = extractIndex(requestBody);

            AiFailureAnalysisResult result;

            if (latestOnly) {
                result = analysisService.analyzeLatestFailureByIndex(index);
            } else {
                result = analysisService.analyzeFailureByIndex(index);
            }

            String json = """
                    {
                      "testName": "%s",
                      "browser": "%s",
                      "failureCategory": "%s",
                      "likelyRootCause": "%s",
                      "possibleCauses": "%s",
                      "recommendedFix": "%s",
                      "suggestedCode": "%s",
                      "confidence": "%s"
                    }
                    """.formatted(
                    escapeJson(result.testName()),
                    escapeJson(result.browser()),
                    escapeJson(result.failureCategory()),
                    escapeJson(result.likelyRootCause()),
                    escapeJson(result.possibleCauses()),
                    escapeJson(result.recommendedFix()),
                    escapeJson(result.suggestedCode()),
                    escapeJson(result.confidence())
            );

            sendResponse(exchange, 200, json);

        } catch (IllegalArgumentException exception) {

            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid failure index or request\"}");

        } catch (IndexOutOfBoundsException exception) {

            sendResponse(exchange, 404,
                    "{\"error\":\"Failure index not found\"}");

        } catch (Exception exception) {

            exception.printStackTrace();

            sendResponse(exchange, 500,
                    "{\"error\":\"AI analysis failed. Check the Java server console.\"}");
        }
    }

    private int extractIndex(String requestBody) {

        String trimmed = requestBody.trim();

        if (!trimmed.matches("\\{\\s*\"index\"\\s*:\\s*\\d+\\s*}")) {
            throw new IllegalArgumentException(
                    "Request must contain a non-negative index");
        }

        String number = trimmed.replaceAll(
                "^\\{\\s*\"index\"\\s*:\\s*(\\d+)\\s*}$", "$1");

        return Integer.parseInt(number);
    }

    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private void sendResponse(
            HttpExchange exchange,
            int status,
            String response) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "GET, POST, OPTIONS");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type");

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        if (status == 204) {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
            return;
        }

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    public void stop() {

        if (server != null) {
            server.stop(0);
            System.out.println("AI Analysis HTTP Server stopped.");
        }
    }
}
