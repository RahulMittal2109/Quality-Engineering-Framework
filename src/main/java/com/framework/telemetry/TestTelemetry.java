package com.framework.telemetry;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;

import java.net.URI;

public final class TestTelemetry {
    private static final String TRACER_NAME = "quality-engineering-framework";
    private static final TelemetryRuntime RUNTIME = initialize();
    private static final ThreadLocal<Span> CURRENT_SPAN = new ThreadLocal<>();

    private TestTelemetry() {
    }

    private static TelemetryRuntime initialize() {
        String endpoint = System.getenv("OTEL_EXPORTER_OTLP_TRACES_ENDPOINT");
        if (endpoint == null || endpoint.isBlank()) {
            return new TelemetryRuntime(OpenTelemetry.noop().getTracer(TRACER_NAME), null);
        }

        URI endpointUri = URI.create(endpoint);
        String scheme = endpointUri.getScheme();
        if (!("http".equals(scheme) || "https".equals(scheme))
                || endpointUri.getHost() == null
                || endpointUri.getUserInfo() != null
                || endpointUri.getQuery() != null
                || endpointUri.getFragment() != null) {
            throw new IllegalArgumentException(
                    "OTEL_EXPORTER_OTLP_TRACES_ENDPOINT must be an HTTP(S) URL without embedded credentials");
        }

        OtlpHttpSpanExporter exporter = OtlpHttpSpanExporter.builder()
                .setEndpoint(endpoint)
                .build();
        SdkTracerProvider provider = SdkTracerProvider.builder()
                .setResource(Resource.getDefault().toBuilder()
                        .put("service.name", "quality-engineering-framework")
                        .build())
                .addSpanProcessor(BatchSpanProcessor.builder(exporter).build())
                .build();
        OpenTelemetrySdk sdk = OpenTelemetrySdk.builder()
                .setTracerProvider(provider)
                .build();
        return new TelemetryRuntime(sdk.getTracer(TRACER_NAME), provider);
    }

    public static void startTest(String testName) {
        Span span = RUNTIME.tracer().spanBuilder("test " + testName).startSpan();
        span.setAttribute("test.name", testName);
        CURRENT_SPAN.set(span);
    }

    public static void finishTest(String status, Throwable failure) {
        Span span = CURRENT_SPAN.get();
        if (span == null) {
            return;
        }

        span.setAttribute("test.status", status);
        if (failure != null) {
            span.setAttribute("error.type", failure.getClass().getName());
            span.setStatus(StatusCode.ERROR);
        }
        span.end();
        CURRENT_SPAN.remove();
    }

    public static void shutdown() {
        if (RUNTIME.provider() != null) {
            RUNTIME.provider().close();
        }
    }

    private record TelemetryRuntime(Tracer tracer, SdkTracerProvider provider) {
    }
}
