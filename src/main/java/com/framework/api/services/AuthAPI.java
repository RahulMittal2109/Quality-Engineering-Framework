package com.framework.api.services;

import com.framework.api.requestbuilder.RequestBuilder;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthAPI {
    public Response register(String email, String password) {
        return given()
                .spec(RequestBuilder.spec())
                .body(Map.of("email", email, "password", password))
                .when()
                .post("/auth/register");
    }

    public Response login(String email, String password) {
        return given()
                .spec(RequestBuilder.spec())
                .body(Map.of("email", email, "password", password))
                .when()
                .post("/auth/login");
    }

    public Response currentUser(String bearerToken) {
        return given()
                .spec(RequestBuilder.spec(bearerToken))
                .when()
                .get("/auth/me");
    }

    public Response currentUserWithoutToken() {
        return given()
                .spec(RequestBuilder.spec())
                .when()
                .get("/auth/me");
    }
}
