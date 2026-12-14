package com.framework.tests.performance;

import com.framework.tests.api.ApiTestGuard;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.SkipException;

public final class PerformanceLoadGuard {
    private static final Logger LOGGER = LogManager.getLogger(PerformanceLoadGuard.class);

    private PerformanceLoadGuard() {
    }

    public static void requireApprovedLocalTarget(boolean mutating) {
        if (!"true".equalsIgnoreCase(System.getenv("API_PERF_LOAD_APPROVED"))) {
            skip("Set API_PERF_LOAD_APPROVED=true to run bounded local performance/load tests.");
        }
        try {
            ApiTestGuard.requireLocalTarget();
            if (mutating) {
                ApiTestGuard.requireLocalMutationTarget();
            }
        } catch (SkipException exception) {
            LOGGER.warn("Performance/load scenario skipped: {}", exception.getMessage());
            throw exception;
        }
    }

    public static Credentials credentials() {
        String email = System.getenv("PERF_API_EMAIL");
        String password = System.getenv("PERF_API_PASSWORD");
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            skip("Set PERF_API_EMAIL and PERF_API_PASSWORD for login performance/load tests.");
        }
        return new Credentials(email, password);
    }

    private static void skip(String reason) {
        LOGGER.warn("Performance/load scenario skipped: {}", reason);
        throw new SkipException(reason);
    }

    public record Credentials(String email, String password) {
    }
}
