package com.framework.tests.api;

import com.framework.core.ConfigReader;
import org.testng.SkipException;

import java.net.URI;

public final class ApiTestGuard {
    private ApiTestGuard() {
    }

    public static void requireLocalTarget() {
        URI apiUri = URI.create(ConfigReader.getRequired("api.url"));
        String host = apiUri.getHost();
        if (host == null || !(host.equalsIgnoreCase("localhost")
                || host.equals("127.0.0.1")
                || host.equals("::1")
                || host.endsWith(".localhost"))) {
            throw new SkipException("This API test is restricted to a local API target.");
        }
    }

    public static void requireLocalMutationTarget() {
        if (!"true".equalsIgnoreCase(System.getenv("API_ALLOW_MUTATIONS"))) {
            throw new SkipException("Set API_ALLOW_MUTATIONS=true to run API tests that create or modify data.");
        }
        requireLocalTarget();
    }
}
