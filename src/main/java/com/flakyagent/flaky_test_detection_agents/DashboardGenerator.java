
package com.flakyagent.flaky_test_detection_agents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class DashboardGenerator {

	public void generateDashboard(TestHealthMetrics metrics) throws IOException {

		TestHistoryRepository repository = new TestHistoryRepository();

		var browserMetrics = repository.getBrowserHealthMetrics();
		var dailyMetrics = repository.getDailyExecutionMetrics();

		Path dashboardPath = Path.of("reports", "test-health-dashboard.html");

		Files.createDirectories(dashboardPath.getParent());

		String html = """
				                <!DOCTYPE html>
				                <html lang="en">
				                <head>
				                    <meta charset="UTF-8">
				                    <meta name="viewport"
				                          content="width=device-width, initial-scale=1.0">
				                    <title>Test Health Dashboard</title>

				                    <style>
				                        body {
				                            font-family: Arial, sans-serif;
				                            background: #f1f5f9;
				                            margin: 0;
				                            padding: 30px;
				                            color: #1e293b;
				                        }

				                        h1 {
				                            margin-bottom: 5px;
				                        }

				                        .subtitle {
				                            color: #64748b;
				                            margin-bottom: 30px;
				                        }

				                        .dashboard {
				                            display: grid;
				                            grid-template-columns:
				                                repeat(auto-fit, minmax(200px, 1fr));
				                            gap: 20px;
				                        }

				                        .card {
				                            background: white;
				                            padding: 25px;
				                            border-radius: 12px;
				                            box-shadow: 0 3px 12px
				                                rgba(0,0,0,0.06);
				                        }

				                        .card h3 {
				                            color: #64748b;
				                            font-size: 15px;
				                        }

				                        .value {
				                            font-size: 32px;
				                            font-weight: bold;
				                            margin-top: 15px;
				                        }

				                        .green { color: #16a34a; }
				                        .red { color: #dc2626; }
				                        .blue { color: #2563eb; }
				                        .orange { color: #ea580c; }

				                        .progress-container {
				                            background: #e2e8f0;
				                            height: 18px;
				                            border-radius: 10px;
				                            overflow: hidden;
				                            margin-top: 15px;
				                        }

				                        .progress {
				                            background: #16a34a;
				                            height: 100%;
				                        }

				                        .section {
				                            background: white;
				                            margin-top: 25px;
				                            padding: 25px;
				                            border-radius: 12px;
				                        }

				                        table {
				    width: 100%;
				    border-collapse: collapse;
				    margin-top: 20px;
				}

				th, td {
				    padding: 14px;
				    text-align: left;
				    border-bottom: 1px solid #e2e8f0;
				}

				th {
				    background: #f8fafc;
				    color: #475569;
				}

				.pass-rate {
				    color: #16a34a;
				    font-weight: bold;
				}

				.table-container {
				    overflow-x: auto;
				}

				                        @media(max-width: 600px) {
				                            body { padding: 15px; }
				                        }
				                    </style>
				                </head>

				                <body>

				                    <h1>Test Health Dashboard</h1>
				                    <p class="subtitle">
				                        Flaky Test Detection Agent | Execution Overview
				                    </p>

				                    <div class="dashboard">

				                        <div class="card">
				                            <h3>Total Executions</h3>
				                            <div class="value blue">{{total}}</div>
				                        </div>

				                        <div class="card">
				                            <h3>Passed Tests</h3>
				                            <div class="value green">{{passed}}</div>
				                        </div>

				                        <div class="card">
				                            <h3>Failed Tests</h3>
				                            <div class="value red">{{failed}}</div>
				                        </div>

				                        <div class="card">
				                            <h3>Skipped Tests</h3>
				                            <div class="value orange">{{skipped}}</div>
				                        </div>

				                        <div class="card">
				                            <h3>Pass Rate</h3>
				                            <div class="value green">{{passRate}}%</div>
				                        </div>

				                        <div class="card">
				                            <h3>Failure Rate</h3>
				                            <div class="value red">{{failureRate}}%</div>
				                        </div>

				                        <div class="card">
				                            <h3>Flaky Tests</h3>
				                            <div class="value orange">{{flaky}}</div>
				                        </div>

				                    </div>

				                    <div class="section">
				                        <h2>Execution Pass Rate</h2>
				                        <p>{{passRate}}% of completed executions passed.</p>

				                        <div class="progress-container">
				                            <div class="progress"
				                                 style="width: {{passRate}}%">
				                            </div>
				                        </div>
				                    </div>
				                    <div class="section">
				                  <h2>Browser-wise Health Statistics</h2>

				                  <div class="table-container">
				        <table>
				            <thead>
				                <tr>
				                    <th>Browser</th>
				                    <th>Total</th>
				                    <th>Passed</th>
				                    <th>Failed</th>
				                    <th>Skipped</th>
				                    <th>Pass Rate</th>
				                </tr>
				            </thead>

				            <tbody>
				                {{browserRows}}
				            </tbody>
				        </table>
				    </div>
				</div>

				<div class="section">
				    <h2>Daily Execution Trend</h2>
				    <p>Daily passed, failed and skipped executions.</p>
				    <canvas id="executionTrendChart"></canvas>
				</div>

				<div class="section">
				    <h2>Daily Pass Rate Trend</h2>
				    <p>Daily pass rate excluding skipped executions.</p>
				    <canvas id="passRateChart"></canvas>
				</div>

				<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
				<script>
				    const dates = [{{dates}}];

				    const passed = [{{dailyPassed}}];
				    const failed = [{{dailyFailed}}];
				    const skipped = [{{dailySkipped}}];
				    const passRates = [{{dailyPassRates}}];

				    new Chart(document.getElementById('executionTrendChart'), {
				        type: 'bar',
				        data: {
				            labels: dates,
				            datasets: [
				    {
				        label: 'Passed',
				        data: passed,
				        backgroundColor: '#22c55e',
				        borderColor: '#16a34a',
				        borderWidth: 1
				    },
				    {
				        label: 'Failed',
				        data: failed,
				        backgroundColor: '#ef4444',
				        borderColor: '#dc2626',
				        borderWidth: 1
				    },
				    {
				        label: 'Skipped',
				        data: skipped,
				        backgroundColor: '#f59e0b',
				        borderColor: '#d97706',
				        borderWidth: 1
				    }
				            ]
				        },
				        options: {
				            responsive: true,
				            scales: {
				                x: { stacked: true },
				                y: { stacked: true, beginAtZero: true }
				            }
				        }
				    });

				    new Chart(document.getElementById('passRateChart'), {
				        type: 'line',
				        data: {
				            labels: dates,
				            datasets: [{
				    label: 'Pass Rate (%)',
				    data: passRates,
				    borderColor: '#2563eb',
				    backgroundColor: 'rgba(37, 99, 235, 0.15)',
				    pointBackgroundColor: '#2563eb',
				    pointRadius: 6,
				    borderWidth: 3,
				    tension: 0.3,
				    fill: true
				}]
				        },
				        options: {
				            responsive: true,
				            scales: {
				                y: {
				                    beginAtZero: true,
				                    max: 100
				                }
				            }
				        }
				    });
				</script>

				<!-- Generated Reports Section -->
				<div class="section">

				    <h2>Generated Reports</h2>

				    <p>Download or open the latest test execution reports.</p>

				    <div style="display: flex; gap: 15px; flex-wrap: wrap;">

				        <a href="test-health-report.csv"
				           download
				           style="background: #16a34a; color: white;
				                  padding: 12px 20px; border-radius: 8px;
				                  text-decoration: none;">
				            Download CSV Report
				        </a>

				        <a href="test-health-report.pdf"
				           target="_blank"
				           style="background: #2563eb; color: white;
				                  padding: 12px 20px; border-radius: 8px;
				                  text-decoration: none;">
				            Open PDF Report
				        </a>

				    </div>

				</div>

				                </body>
				                </html>
				                """;

		html = html.replace("{{total}}", String.valueOf(metrics.getTotalExecutions()));

		html = html.replace("{{passed}}", String.valueOf(metrics.getPassed()));

		html = html.replace("{{failed}}", String.valueOf(metrics.getFailed()));

		html = html.replace("{{skipped}}", String.valueOf(metrics.getSkipped()));

		html = html.replace("{{passRate}}", String.format(Locale.ROOT, "%.2f", metrics.getPassRate()));

		html = html.replace("{{failureRate}}", String.format(Locale.ROOT, "%.2f", metrics.getFailureRate()));

		html = html.replace("{{flaky}}", String.valueOf(metrics.getFlakyTests()));

		StringBuilder browserRows = new StringBuilder();

		for (BrowserHealthMetrics browser : browserMetrics) {

			browserRows.append("<tr>");

			browserRows.append("<td>").append(browser.getBrowser()).append("</td>");

			browserRows.append("<td>").append(browser.getTotalExecutions()).append("</td>");

			browserRows.append("<td>").append(browser.getPassed()).append("</td>");

			browserRows.append("<td>").append(browser.getFailed()).append("</td>");

			browserRows.append("<td>").append(browser.getSkipped()).append("</td>");

			browserRows.append("<td class='pass-rate'>")
					.append(String.format(Locale.ROOT, "%.2f%%", browser.getPassRate())).append("</td>");

			browserRows.append("</tr>");
		}

		// IMPORTANT: Keep this OUTSIDE the for loop.
		html = html.replace("{{browserRows}}", browserRows.toString());
		StringBuilder dates = new StringBuilder();
		StringBuilder dailyPassed = new StringBuilder();
		StringBuilder dailyFailed = new StringBuilder();
		StringBuilder dailySkipped = new StringBuilder();
		StringBuilder dailyPassRates = new StringBuilder();

		for (DailyExecutionMetrics daily : dailyMetrics) {

			dates.append("'").append(daily.getExecutionDate()).append("',");

			dailyPassed.append(daily.getPassed()).append(",");
			dailyFailed.append(daily.getFailed()).append(",");
			dailySkipped.append(daily.getSkipped()).append(",");

			dailyPassRates.append(String.format(Locale.ROOT, "%.2f", daily.getPassRate())).append(",");
		}

		html = html.replace("{{dates}}", dates.toString());
		html = html.replace("{{dailyPassed}}", dailyPassed.toString());
		html = html.replace("{{dailyFailed}}", dailyFailed.toString());
		html = html.replace("{{dailySkipped}}", dailySkipped.toString());
		html = html.replace("{{dailyPassRates}}", dailyPassRates.toString());

		Files.writeString(dashboardPath, html);

		System.out.println("Dashboard generated: " + dashboardPath.toAbsolutePath());
	}
}
