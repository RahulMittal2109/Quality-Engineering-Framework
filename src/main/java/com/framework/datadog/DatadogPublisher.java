package com.framework.datadog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public class DatadogPublisher {
    private static final Set<String> ALLOWED_SITES = Set.of(
            "datadoghq.com",
            "datadoghq.eu",
            "us3.datadoghq.com",
            "us5.datadoghq.com",
            "ap1.datadoghq.com",
            "ap2.datadoghq.com",
            "ddog-gov.com");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private DatadogPublisher() {
    }

    public static boolean isConfigured() {
        String apiKey = System.getenv("DD_API_KEY");
        return apiKey != null && !apiKey.isBlank();
    }

    public static void publish(String testName, String status) throws IOException, InterruptedException {
        String apiKey = System.getenv("DD_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("DD_API_KEY is required to publish Datadog metrics");
        }

        String site = System.getenv("DD_SITE");
        if (site == null || site.isBlank()) {
            site = "datadoghq.com";
        }
        if (!ALLOWED_SITES.contains(site)) {
            throw new IllegalArgumentException("Unsupported Datadog site: " + site);
        }

        long timestamp = Instant.now().getEpochSecond();
        ArrayNode point = MAPPER.createArrayNode().add(timestamp).add(1);
        ArrayNode points = MAPPER.createArrayNode().add(point);
        ArrayNode tags = MAPPER.valueToTree(List.of(
                "test_name:" + testName,
                "status:" + status,
                "service:quality-engineering-framework"));
        ObjectNode metric = MAPPER.createObjectNode()
                .put("metric", "quality_engineering.test.result")
                .put("type", 1)
                .put("interval", 60);
        metric.set("points", points);
        metric.set("tags", tags);
        ObjectNode payloadNode = MAPPER.createObjectNode();
        payloadNode.set("series", MAPPER.createArrayNode().add(metric));
        String payload = MAPPER.writeValueAsString(payloadNode);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api." + site + "/api/v2/series"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("DD-API-KEY", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<Void> response = HttpClient.newHttpClient().send(
                request, HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Datadog metric submission failed with HTTP "
                    + response.statusCode());
        }
    }
}
