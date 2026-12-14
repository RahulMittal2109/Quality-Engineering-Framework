package com.framework.api.services;

import com.framework.api.requestbuilder.RequestBuilder;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ConfigAPI {
    public Response getPublicConfig() {
        return given()
                .spec(RequestBuilder.spec())
                .when()
                .get("/config");
    }
}
