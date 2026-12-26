
package com.flakyagent.flaky_test_detection_agents;

public class AiAnalysisServerLauncher {

    public static void main(String[] args) throws Exception {

        // Use the production database by default.
        // Pass a database path as an argument to use another database.
        String dbPath = (args.length > 0 && !args[0].isBlank())
                ? args[0]
                : "reports/test-history.db";

        System.out.println("Using database: " + dbPath);

        TestHistoryRepository repository =
                new TestHistoryRepository("jdbc:sqlite:" + dbPath);

        FailureAnalysisService failureAnalysisService =
                new FailureAnalysisService(
                        repository,
                        new FailureClassifier()
                );

        AiFailureAnalysisService aiFailureAnalysisService =
                new AiFailureAnalysisService();

        HistoricalAiFailureAnalysisService analysisService =
                new HistoricalAiFailureAnalysisService(
                        failureAnalysisService,
                        aiFailureAnalysisService
                );

        AiAnalysisHttpServer server =
                new AiAnalysisHttpServer(analysisService);

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop)
        );

        server.start();
    }
}
