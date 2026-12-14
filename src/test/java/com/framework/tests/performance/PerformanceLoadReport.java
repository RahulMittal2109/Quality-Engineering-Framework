package com.framework.tests.performance;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.framework.reporting.ExtentManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class PerformanceLoadReport {
    private static final Logger LOGGER = LogManager.getLogger(PerformanceLoadReport.class);
    private static final String RUN_ID = runId();
    private static final Path RESULTS = Path.of("reports", "performance-load-results.csv");
    private static final Path HTML_REPORT = Path.of("reports", "performance-load-analysis.html");
    private static final int CHART_WIDTH = 900;
    private static final int CHART_HEIGHT = 450;

    private PerformanceLoadReport() {
    }

    public static synchronized void initialize() {
        try {
            Files.createDirectories(RESULTS.getParent());
            List<LoadTestRunner.Result> runResults = readCurrentRunResults();
            writeHtmlReport(runResults);
            for (String module : modules()) {
                writeChart(module, runResults);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to initialize performance/load reports.", exception);
        }
    }

    public static synchronized void publish(LoadTestRunner.Result result) {
        try {
            Files.createDirectories(RESULTS.getParent());
            appendResult(result);
            List<LoadTestRunner.Result> runResults = readCurrentRunResults();
            writeHtmlReport(runResults);
            initializeCharts(runResults);
            Path chart = writeChart(result.module(), runResults);
            ExtentManager.getTest().info(
                    result.module() + " normal-versus-peak latency graph",
                    MediaEntityBuilder.createScreenCaptureFromPath(chart.toString()).build());
            LOGGER.info("Performance/load report updated: {} (run {}).", HTML_REPORT, RUN_ID);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write performance/load reports.", exception);
        }
    }

    private static void initializeCharts(List<LoadTestRunner.Result> runResults) throws IOException {
        for (String module : modules()) {
            writeChart(module, runResults);
        }
    }

    private static void appendResult(LoadTestRunner.Result result) throws IOException {
        boolean writeHeader = !Files.exists(RESULTS) || Files.size(RESULTS) == 0;
        try (var writer = Files.newBufferedWriter(RESULTS, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (writeHeader) {
                writer.write("RunId,Module,Condition,Attempts,Failures,ErrorRatePercent,DurationMs,AverageMs,P95Ms,MinMs,MaxMs,ThroughputPerSecond");
                writer.newLine();
            }
            writer.write(String.format(Locale.ROOT, "%s,%s,%s,%d,%d,%.2f,%d,%.2f,%.2f,%d,%d,%.2f",
                    RUN_ID, result.module(), result.condition(), result.attempts(), result.failures(),
                    result.errorRatePercent(), result.durationMillis(), result.averageMillis(), result.p95Millis(),
                    result.minimumMillis(), result.maximumMillis(), result.throughputPerSecond()));
            writer.newLine();
        }
    }

    private static List<LoadTestRunner.Result> readCurrentRunResults() throws IOException {
        List<LoadTestRunner.Result> results = new ArrayList<>();
        if (!Files.exists(RESULTS)) {
            return results;
        }
        List<String> lines = Files.readAllLines(RESULTS, StandardCharsets.UTF_8);
        for (int lineIndex = 1; lineIndex < lines.size(); lineIndex++) {
            String line = lines.get(lineIndex);
            String[] fields = line.split(",", -1);
            if (fields.length == 12 && fields[0].equals(RUN_ID)) {
                results.add(new LoadTestRunner.Result(
                        fields[1], fields[2], Integer.parseInt(fields[3]), Integer.parseInt(fields[4]),
                        Long.parseLong(fields[6]), Double.parseDouble(fields[7]), Double.parseDouble(fields[8]),
                        Long.parseLong(fields[9]), Long.parseLong(fields[10]), Double.parseDouble(fields[11])));
            }
        }
        return results;
    }

    private static void writeHtmlReport(List<LoadTestRunner.Result> results) throws IOException {
        Map<String, Map<String, LoadTestRunner.Result>> byModule = groupResults(results);
        StringBuilder html = new StringBuilder("""
                <!doctype html>
                <html><head><meta charset="utf-8"><title>EventHub Performance and Load Analysis</title>
                <style>
                body{font-family:Arial,sans-serif;margin:28px;color:#202124}
                table{border-collapse:collapse;width:100%;margin:16px 0 32px}
                th,td{border:1px solid #c9cdd2;padding:8px;text-align:left}
                th{background:#163b65;color:white}
                img{max-width:100%;height:auto;border:1px solid #ddd}
                .note{background:#fff4d6;padding:12px;border-left:4px solid #e0a800}
                </style></head><body>
                <h1>EventHub Performance and Load Analysis</h1>
                """);
        html.append("<p><b>Run ID:</b> ").append(escape(RUN_ID)).append("</p>")
                .append("<p>Charts compare sequential normal measurements with the bounded concurrent peak profile. ")
                .append("No pass/fail latency SLA was supplied; values are measurements, not capacity guarantees.</p>")
                .append("<div class=\"note\">Execution is restricted to an explicitly approved local API target. ")
                .append("Update Booking is omitted because the published API has no update-booking endpoint.</div>");
        html.append("<table><thead><tr><th>Module</th><th>Condition</th><th>Attempts</th><th>Failures</th>")
                .append("<th>Error Rate (%)</th>")
                .append("<th>Avg (ms)</th><th>P95 (ms)</th><th>Min (ms)</th><th>Max (ms)</th>")
                .append("<th>Throughput (req/s)</th></tr></thead><tbody>");
        for (String module : modules()) {
            Map<String, LoadTestRunner.Result> conditions = byModule.getOrDefault(module, Map.of());
            for (String condition : List.of("Normal", "Peak")) {
                LoadTestRunner.Result result = conditions.get(condition);
                html.append("<tr><td>").append(escape(module)).append("</td><td>")
                        .append(condition).append("</td>");
                if (result == null) {
                    html.append("<td colspan=\"8\">Not executed in this run</td>");
                } else {
                    html.append("<td>").append(result.attempts()).append("</td><td>")
                            .append(result.failures()).append("</td><td>")
                            .append(format(result.errorRatePercent())).append("</td><td>")
                            .append(format(result.averageMillis())).append("</td><td>")
                            .append(format(result.p95Millis())).append("</td><td>")
                            .append(result.minimumMillis()).append("</td><td>")
                            .append(result.maximumMillis()).append("</td><td>")
                            .append(format(result.throughputPerSecond())).append("</td>");
                }
                html.append("</tr>");
            }
        }
        html.append("</tbody></table>");
        for (String module : modules()) {
            Map<String, LoadTestRunner.Result> conditions = byModule.getOrDefault(module, Map.of());
            String imageName = chartName(module);
            html.append("<h2>").append(escape(module)).append("</h2><img src=\"charts/")
                    .append(escape(imageName)).append("\" alt=\"")
                    .append(escape(module)).append(" normal and peak latency comparison\">");
        }
        html.append("</body></html>");
        Files.writeString(HTML_REPORT, html.toString(), StandardCharsets.UTF_8);
    }

    private static Path writeChart(String module, List<LoadTestRunner.Result> results) throws IOException {
        Map<String, LoadTestRunner.Result> conditions = groupResults(results)
                .getOrDefault(module, Map.of());
        Path charts = Path.of("reports", "charts");
        Files.createDirectories(charts);
        Path chart = charts.resolve(chartName(module));
        BufferedImage image = new BufferedImage(CHART_WIDTH, CHART_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, CHART_WIDTH, CHART_HEIGHT);
            drawChart(graphics, module, conditions);
        } finally {
            graphics.dispose();
        }
        ImageIO.write(image, "png", chart.toFile());
        return chart;
    }

    private static void drawChart(Graphics2D graphics, String module,
                                  Map<String, LoadTestRunner.Result> conditions) {
        graphics.setColor(new Color(32, 33, 36));
        graphics.setFont(new Font("Arial", Font.BOLD, 21));
        graphics.drawString(module + " - Normal vs Peak Latency", 34, 36);
        graphics.setFont(new Font("Arial", Font.PLAIN, 13));
        graphics.drawString("Latency in milliseconds (lower is better)", 34, 59);

        int left = 80;
        int top = 92;
        int bottom = 350;
        int plotWidth = 760;
        double maximum = 1;
        for (String condition : List.of("Normal", "Peak")) {
            LoadTestRunner.Result result = conditions.get(condition);
            if (result != null) {
                maximum = Math.max(maximum, Math.max(result.averageMillis(), result.p95Millis()));
            }
        }
        maximum *= 1.2;

        graphics.setFont(new Font("Arial", Font.PLAIN, 11));
        graphics.setStroke(new BasicStroke(1));
        for (int tick = 0; tick <= 4; tick++) {
            int y = bottom - (bottom - top) * tick / 4;
            graphics.setColor(new Color(220, 224, 228));
            graphics.drawLine(left, y, left + plotWidth, y);
            graphics.setColor(new Color(70, 74, 79));
            graphics.drawString(format(maximum * tick / 4) + " ms", 24, y + 4);
        }
        graphics.setColor(new Color(70, 74, 79));
        graphics.drawLine(left, top, left, bottom);
        graphics.drawLine(left, bottom, left + plotWidth, bottom);

        Color[] colors = {new Color(45, 114, 189), new Color(232, 139, 43)};
        String[] measures = {"Average", "P95"};
        String[] names = {"Normal", "Peak"};
        int[] groupCenters = {left + 230, left + 570};
        for (int group = 0; group < names.length; group++) {
            LoadTestRunner.Result result = conditions.get(names[group]);
            if (result == null) {
                graphics.setColor(new Color(100, 100, 100));
                graphics.drawString(names[group] + ": not run", groupCenters[group] - 50, bottom + 30);
                continue;
            }
            double[] values = {result.averageMillis(), result.p95Millis()};
            for (int measure = 0; measure < values.length; measure++) {
                int height = (int) Math.round(values[measure] / maximum * (bottom - top));
                int x = groupCenters[group] + measure * 78 - 55;
                int y = bottom - height;
                graphics.setColor(colors[measure]);
                graphics.fillRoundRect(x, y, 56, height, 8, 8);
                graphics.setColor(new Color(32, 33, 36));
                graphics.drawString(format(values[measure]), x + 7, Math.max(top - 6, y - 6));
            }
            graphics.setColor(new Color(32, 33, 36));
            graphics.drawString(names[group], groupCenters[group] - 28, bottom + 30);
        }

        graphics.setFont(new Font("Arial", Font.PLAIN, 13));
        int legendY = 410;
        graphics.setColor(colors[0]);
        graphics.fillRect(290, legendY - 12, 16, 16);
        graphics.setColor(new Color(32, 33, 36));
        graphics.drawString(measures[0], 312, legendY);
        graphics.setColor(colors[1]);
        graphics.fillRect(410, legendY - 12, 16, 16);
        graphics.setColor(new Color(32, 33, 36));
        graphics.drawString(measures[1], 432, legendY);
    }

    private static Map<String, Map<String, LoadTestRunner.Result>> groupResults(
            List<LoadTestRunner.Result> results) {
        Map<String, Map<String, LoadTestRunner.Result>> grouped = new LinkedHashMap<>();
        for (LoadTestRunner.Result result : results) {
            grouped.computeIfAbsent(result.module(), ignored -> new LinkedHashMap<>())
                    .put(result.condition(), result);
        }
        return grouped;
    }

    private static List<String> modules() {
        return List.of("Login", "Events Creation", "Cancel Booking");
    }

    private static String chartName(String module) {
        String slug = module.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        return RUN_ID + "-" + slug + ".png";
    }

    private static String runId() {
        String configured = System.getenv("PERF_RUN_ID");
        if (configured != null && !configured.isBlank()) {
            return configured.replaceAll("[^A-Za-z0-9._-]", "_");
        }
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
