# Flaky Test Detection Agent

A Java-based test automation analytics platform that analyzes historical Selenium test executions, identifies flaky tests, evaluates failure patterns, calculates test risk scores, and generates actionable recommendations.

The platform also provides AI-powered failure analysis using a locally hosted Ollama LLM, alongside an interactive test health dashboard with browser-wise statistics, execution trends, and downloadable CSV and PDF reports.

## Key Features

### 1. Automated Test Execution
- Selenium WebDriver integration.
- TestNG-based test execution.
- Multi-browser support.
- Automatic browser driver management using WebDriverManager.
- Test execution result tracking.

### 2. Flaky Test Detection
- Historical test execution analysis.
- Pass/fail rate calculation.
- Flaky test classification.
- Minimum execution threshold for reliable classification.
- Test stability analysis.

### 3. Failure Pattern Analysis
- Total execution tracking.
- Consecutive failure detection.
- Pass/fail transition analysis.
- Failure recovery tracking.
- Historical failure rate calculation.

### 4. Risk Analysis
- Rule-based test risk scoring.
- Risk classification: Low, Medium, High and Critical.
- Historical risk trend analysis.
- Increasing, decreasing and unchanged risk trends.

### 5. Recommendation Engine
- Rule-based recommendations based on failure patterns.
- Recommendations for consecutive failures.
- Failure-rate-based recommendations.
- Risk-level and trend-based recommendations.
- Insufficient execution history guidance.

### 6. Failure Analysis
- Automatic failure classification.
- Locator failure detection.
- Timeout failure detection.
- Network failure detection.
- Assertion failure detection.
- Browser and application failure detection.
- Root-cause explanations and recommended fixes.

### 7. AI-Powered Failure Analysis
- Local LLM integration using Ollama.
- Qwen 2.5 Coder 1.5B model.
- AI-generated likely root causes.
- Possible cause analysis.
- Recommended fixes.
- Suggested code corrections.
- AI confidence assessment.
- Historical failure investigation.
- Latest unresolved failure analysis.

### 8. Test Health Dashboard
- Total execution count.
- Passed, failed and skipped test counts.
- Overall pass and failure rates.
- Flaky test count.
- Browser-wise health statistics.
- Daily execution trend charts.
- Daily pass-rate trend chart.
- Historical failure analysis.
- Latest unresolved failures.
- Interactive AI analysis panel.

### 9. Report Generation
- CSV test health report.
- PDF test health report.
- Interactive HTML dashboard.
- Browser-wise execution summaries.
- Daily execution statistics.

## Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | 17 compiler target |
| Maven | Build management |
| Selenium | 4.51.0 |
| TestNG | 7.12.0 |
| JUnit Jupiter | 5.11.4 |
| WebDriverManager | 6.4.0 |
| SQLite JDBC | 3.54.1.0 |
| Apache PDFBox | 3.0.5 |
| Chart.js | Dashboard visualizations |
| Ollama | Local LLM runtime |
| Qwen 2.5 Coder | 1.5B local AI model |
| Java HttpClient | AI HTTP communication |
| SQLite | Test history database |

## Project Architecture

```text
Flaky Test Detection Agent
│
├── Test Execution Layer
│   ├── DriverFactory
│   ├── TestExecution
│   ├── TestExecutionListener
│   └── ScreenshotUtils
│
├── Data Storage Layer
│   ├── TestHistoryRepository
│   ├── TestResultRepository
│   └── SQLite Database
│
├── Flaky Detection Layer
│   ├── FlakyTestDetector
│   ├── FlakinessCalculator
│   └── FlakyTestSummary
│
├── Failure Analysis Layer
│   ├── FailureClassifier
│   ├── FailureAnalysisResult
│   ├── FailureAnalysisService
│   ├── FailurePatternAnalyzer
│   ├── RiskScoreCalculator
│   └── RiskTrendAnalyzer
│
├── AI Analysis Layer
│   ├── OllamaClient
│   ├── AiFailureAnalysisResult
│   ├── AiFailureAnalysisService
│   └── HistoricalAiFailureAnalysisService
│
├── API Layer
│   ├── AiAnalysisHttpServer
│   └── AiAnalysisServerLauncher
│
├── Recommendation Layer
│   └── TestRecommendationEngine
│
├── Dashboard & Reporting Layer
│   ├── TestHealthMetrics
│   ├── BrowserHealthMetrics
│   ├── DailyExecutionMetrics
│   ├── DashboardGenerator
│   ├── CsvReportGenerator
│   └── PdfReportGenerator
│
└── Test Layer
    ├── Unit Tests
    └── Integration Tests
```

## Project Structure

```text
flaky-test-detection-agent/
│
├── reports/
│   ├── test-health-dashboard.html
│   ├── test-health-report.csv
│   ├── test-health-report.pdf
│   └── test-history.db
│
├── src/
│   ├── main/java/com/flakyagent/
│   │   └── flaky_test_detection_agents/
│   │
│   └── test/java/com/flakyagent/
│       └── flaky_test_detection_agents/
│
├── pom.xml
├── testng.xml
└── README.md
```

## Prerequisites

- Java JDK 17 or later.
- Apache Maven.
- Google Chrome, Firefox, Edge or another supported browser.
- Git.
- Ollama for local AI analysis.
- Internet connection for Maven dependencies and Chart.js CDN.

## Installation

Clone the repository:

```bash
git clone https://github.com/sowrav023/flaky-test-detection-agent.git
```

Navigate to the project directory:

```bash
cd flaky-test-detection-agent
```

Compile the project:

```bash
mvn clean compile
```

Run automated tests:

```bash
mvn clean test
```

## Running the Application

### 1. Generate Flaky Test Analysis

Run the `FlakyTestDetector` main class using your IDE or the appropriate Maven execution command.

### 2. Generate the HTML Dashboard

```powershell
mvn exec:java "-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.DashboardLauncher"
```

Open the generated dashboard:

```powershell
Start-Process ".\reports\test-health-dashboard.html"
```

### 3. Generate CSV Report

```powershell
mvn exec:java "-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.CsvReportLauncher"
```

### 4. Generate PDF Report

```powershell
mvn exec:java "-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.PdfReportLauncher"
```

Generated reports are stored in the `reports/` directory.

## AI-Powered Failure Analysis

The project uses Ollama to run a local language model for AI-powered failure investigation.

This approach avoids depending on a paid cloud LLM API for each analysis request.

### 1. Install Ollama

Download and install Ollama:

https://ollama.com/

### 2. Download the AI Model

```powershell
ollama pull qwen2.5-coder:1.5b
```

### 3. Start Ollama

```powershell
ollama serve
```

If Ollama is already running as a background service, a separate `ollama serve` command may not be necessary.

### 4. Verify the Model

```powershell
ollama run qwen2.5-coder:1.5b
```

### 5. Start the AI Analysis HTTP Server

Open a separate terminal in the project directory:

```powershell
mvn exec:java "-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.AiAnalysisServerLauncher"
```

The server runs locally at:

```text
http://127.0.0.1:8080
```

Keep the server running while using the dashboard's AI analysis features.

### 6. Available API Endpoints

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/health` | GET | Check server health |
| `/api/analyze` | POST | Analyze historical failures |
| `/api/analyze/latest` | POST | Analyze latest unresolved failures |

Example request:

```json
{
  "index": 0
}
```

The index identifies a failure in the corresponding failure list.

**Important:** The AI HTTP server is intended for local development and is bound to `127.0.0.1`. Do not expose it publicly without appropriate authentication and security controls.

### 7. Dashboard AI Features

The dashboard provides two separate failure investigation workflows:

- **Historical Failure Analysis:** Investigates failures from previous test executions, including failures that subsequently recovered.
- **Latest Unresolved Failure Analysis:** Investigates only tests whose latest execution is FAIL.

AI-generated results include:

- Likely root cause.
- Possible causes.
- Recommended fix.
- Suggested code.
- Confidence assessment.

The dashboard also provides a copy-code feature for suggested corrections.

## Database

The application uses SQLite to store historical test execution information.

Database location:

```text
reports/test-history.db
```

The execution history includes:

- Test name.
- Browser.
- Execution status.
- Execution duration.
- Exception information.
- Error message.
- Screenshot path.
- Execution timestamp.

Historical execution data is used for flaky test identification, risk analysis, failure classification and dashboard reporting.

The latest unresolved failure analysis uses the most recent execution for each test/browser combination to avoid treating recovered historical failures as current failures.

## Testing

The project includes unit and integration tests for:

- Flakiness calculation.
- Failure pattern analysis.
- Risk score calculation.
- Risk trend analysis.
- Recommendation engine.
- Flaky detection integration.
- Historical execution analysis.
- Failure classification.
- Latest unresolved failure detection.
- AI response parsing.
- Ollama integration.
- Historical AI failure analysis.

Run the complete test suite:

```powershell
mvn clean test
```

## Architecture

```mermaid
flowchart TD
    A["Selenium + TestNG Test Execution"] --> B["TestExecutionListener"]
    B --> C["TestResultRepository"]
    C --> D[("SQLite Test History")]
    D --> E["TestHistoryRepository"]

    E --> F["Flakiness Calculator"]
    E --> G["Failure Pattern Analyzer"]
    G --> H["Risk Score Calculator"]
    H --> I["Risk Trend Analyzer"]
    I --> J["Test Recommendation Engine"]

    E --> K["Failure Analysis Service"]
    K --> L["Failure Classifier"]

    K --> M["Historical AI Analysis"]
    K --> N["Latest Unresolved Failures"]

    M --> O["Ollama Client"]
    N --> O
    O --> P["Qwen 2.5 Coder"]

    P --> Q["AI Analysis HTTP API"]
    Q --> R["Interactive HTML Dashboard"]

    E --> S["Test Health Metrics"]
    S --> R
    S --> T["CSV Report Generator"]
    S --> U["PDF Report Generator"]
```

## Dashboard Screenshots

### Test Health Dashboard

![Test Health Dashboard](docs/images/dashboard-overview.png)

### Daily Execution Trend

![Daily Execution Trend](docs/images/execution-trend.png)

### Daily Pass Rate Trend

![Daily Pass Rate Trend](docs/images/pass-rate.png)

### Generated Reports

![Generated Reports](docs/images/generated-report.png)

## Future Enhancements

- Predictive flaky test identification.
- Integration with additional CI/CD platforms.
- Jenkins integration.
- Slack or Microsoft Teams notifications.
- Advanced interactive analytics.
- Test execution history comparisons.
- Automated test quarantine recommendations.
- AI-driven test maintenance prioritization.
- More advanced root-cause analysis using execution logs and screenshots.

## Project Goal

The goal of this project is to improve software testing reliability by transforming historical automated test execution data into meaningful quality insights.

Rather than simply reporting whether tests pass or fail, the agent analyzes test behavior, identifies instability patterns, evaluates risk, classifies failures and provides recommendations to help QA teams improve automation reliability.

By combining traditional rule-based test analytics with locally hosted AI failure analysis, the project demonstrates how intelligent automation can improve test maintenance and debugging workflows.

## Author

**Sowrav Kakara**

Automation Engineer | Java | Selenium | TestNG | API Automation | QA Engineering