package com.framework.api.requestbuilder;

import com.framework.core.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class RequestBuilder {
    private RequestBuilder() {
    }

    public static RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getRequired("api.url"))
                .setContentType(ContentType.JSON)
                .addHeader("Accept", ContentType.JSON.toString())
                .build();
    }

    public static RequestSpecification spec(String bearerToken) {
        if (bearerToken == null || bearerToken.isBlank()) {
            throw new IllegalArgumentException("A bearer token is required");
        }
        return spec().header("Authorization", "Bearer " + bearerToken);
    }
}
