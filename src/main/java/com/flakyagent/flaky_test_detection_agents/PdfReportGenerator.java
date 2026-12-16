
package com.flakyagent.flaky_test_detection_agents;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class PdfReportGenerator {

    private static final float LEFT = 50;
    private static final float PAGE_WIDTH = 595;
    private static final float START_Y = 750;
    private static final float LINE_GAP = 22;

    public void generateReport(
            TestHealthMetrics metrics,
            List<BrowserHealthMetrics> browserMetrics)
            throws IOException {

        Path reportPath =
                Path.of("reports", "test-health-report.pdf");

        Files.createDirectories(reportPath.getParent());

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content =
                    new PDPageContentStream(document, page)) {

                float y = START_Y;

                // Report title
                y = writeText(content, "TEST HEALTH REPORT",
                        LEFT, y, 20, true);

                y -= 10;

                y = writeText(content,
                        "Generated: " +
                        LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern(
                                        "dd-MM-yyyy HH:mm")),
                        LEFT, y, 10, false);

                y -= 25;

                // Overall summary
                y = writeText(content, "OVERALL EXECUTION SUMMARY",
                        LEFT, y, 14, true);

                y -= 10;

                y = writeText(content,
                        "Total Executions: " +
                        metrics.getTotalExecutions(),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Passed: " + metrics.getPassed(),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Failed: " + metrics.getFailed(),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Skipped: " + metrics.getSkipped(),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Pass Rate: " +
                        String.format(Locale.ROOT, "%.2f%%",
                                metrics.getPassRate()),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Failure Rate: " +
                        String.format(Locale.ROOT, "%.2f%%",
                                metrics.getFailureRate()),
                        LEFT, y, 11, false);

                y = writeText(content,
                        "Flaky Tests: " + metrics.getFlakyTests(),
                        LEFT, y, 11, false);

                y -= 25;

                // Browser-wise statistics
                y = writeText(content,
                        "BROWSER-WISE HEALTH STATISTICS",
                        LEFT, y, 14, true);

                y -= 15;

                // Table header
                float[] widths = {75, 65, 65, 65, 65, 95};
                String[] headers = {
                    "Browser", "Total", "Passed",
                    "Failed", "Skipped", "Pass Rate"
                };

                float rowHeight = 25;
                float x = LEFT;

                for (int i = 0; i < headers.length; i++) {
                    drawCell(content, x, y, widths[i],
                            rowHeight, headers[i], true);
                    x += widths[i];
                }

                y -= rowHeight;

                for (BrowserHealthMetrics browser : browserMetrics) {

                    String[] values = {
                        browser.getBrowser(),
                        String.valueOf(browser.getTotalExecutions()),
                        String.valueOf(browser.getPassed()),
                        String.valueOf(browser.getFailed()),
                        String.valueOf(browser.getSkipped()),
                        String.format(Locale.ROOT, "%.2f%%",
                                browser.getPassRate())
                    };

                    x = LEFT;

                    for (int i = 0; i < values.length; i++) {
                        drawCell(content, x, y, widths[i],
                                rowHeight, values[i], false);
                        x += widths[i];
                    }

                    y -= rowHeight;
                }

                y -= 30;

                writeText(content,
                        "End of Test Health Report",
                        LEFT, y, 10, true);
            }

            document.save(reportPath.toFile());
        }

        System.out.println(
                "PDF report generated: " +
                reportPath.toAbsolutePath());
    }

    private float writeText(
            PDPageContentStream content,
            String text,
            float x,
            float y,
            float fontSize,
            boolean bold) throws IOException {

        content.beginText();

        content.setFont(
                bold
                ? new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
                : new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                fontSize);

        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();

        return y - LINE_GAP;
    }

    private void drawCell(
            PDPageContentStream content,
            float x,
            float y,
            float width,
            float height,
            String text,
            boolean header) throws IOException {

        content.addRect(x, y - height, width, height);
        content.stroke();

        content.beginText();

        content.setFont(
                header
                ? new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
                : new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                8);

        content.newLineAtOffset(x + 5, y - 16);
        content.showText(text);
        content.endText();
    }
}
