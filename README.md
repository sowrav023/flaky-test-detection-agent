# Flaky Test Detection Agent

A Java-based test automation analytics platform that analyzes historical Selenium test executions, identifies flaky tests, evaluates failure patterns, calculates test risk scores, and generates actionable recommendations.

The project also provides an interactive test health dashboard with browser-wise statistics, execution trends, and downloadable CSV and PDF reports.

## Key Features

### 1. Automated Test Execution
- Selenium WebDriver integration.
- TestNG-based test execution.
- Multi-browser support through WebDriver configuration.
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

### 6. Test Health Dashboard
- Total execution count.
- Passed, failed and skipped test counts.
- Overall pass and failure rates.
- Flaky test count.
- Browser-wise health statistics.
- Daily execution trend charts.
- Daily pass-rate trend chart.

### 7. Report Generation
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
│   ├── FailurePattern
│   ├── FailurePatternAnalyzer
│   ├── RiskScoreCalculator
│   └── RiskTrendAnalyzer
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
flaky-test-detection-agents/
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

### Generate Flaky Test Analysis

Run the `FlakyTestDetector` main class using your IDE or the appropriate Maven execution command.

### Generate the HTML Dashboard

```powershell
mvn exec:java '-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.DashboardLauncher'
```

Open the generated dashboard:

```powershell
Start-Process .\reports\test-health-dashboard.html
```

### Generate CSV Report

```powershell
mvn exec:java '-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.CsvReportLauncher'
```

### Generate PDF Report

```powershell
mvn exec:java '-Dexec.mainClass=com.flakyagent.flaky_test_detection_agents.PdfReportLauncher'
```

Generated reports are stored in the `reports/` directory.

## Database

The application uses SQLite to store historical test execution information.

Database location:

```text
reports/test-history.db
```

The execution history includes:

- Test name
- Browser
- Execution status
- Execution duration
- Exception information
- Error message
- Screenshot path
- Execution timestamp

Historical execution data is used for flaky test identification, risk analysis and dashboard reporting.

## Testing

The project includes unit and integration tests for:

- Flakiness calculation.
- Failure pattern analysis.
- Risk score calculation.
- Risk trend analysis.
- Recommendation engine.
- Flaky detection integration.
- Historical execution analysis.

Run the test suite:

```bash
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

    E --> K["Test Health Metrics"]
    K --> L["Dashboard Generator"]
    J --> M["Flaky Test Detector"]

    L --> N["HTML Dashboard"]
    L --> O["Execution Trend Charts"]
    K --> P["CSV Report Generator"]
    K --> Q["PDF Report Generator"]
```

## Dashboard

### Test Health Dashboard

![Test Health Dashboard](docs/images/dashboard-overview.png)

### Daily Execution Trend

![Daily Execution Trend](docs/images/execution-trend.png)

### Daily Pass Rate Trend

![Daily Pass Rate Trend](docs/images/pass-rate.png)

### Generated Reports

![Generated Reports](docs/images/generated-report.png)



## Future Enhancements

- AI-powered failure analysis.
- Predictive flaky test identification.
- Integration with CI/CD pipelines.
- Jenkins and GitHub Actions integration.
- Slack or Microsoft Teams notifications.
- Advanced interactive analytics.
- Test execution history comparisons.
- Automated test quarantine recommendations.

## Project Goal

The goal of this project is to improve software testing reliability by transforming historical automated test execution data into meaningful quality insights.

Rather than simply reporting whether tests pass or fail, the agent analyzes test behavior, identifies instability patterns, evaluates risk and provides recommendations to help QA teams improve automation reliability.

## Author

**Sowrav Kakara**

Automation Engineer | Java | Selenium | TestNG | API Automation | QA Engineering
