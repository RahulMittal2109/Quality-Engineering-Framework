package com.framework.api.services;

import com.framework.api.payloads.EventPayload;
import com.framework.api.requestbuilder.RequestBuilder;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class EventAPI {
    public Response listEvents(Map<String, ?> queryParameters) {
        return given()
                .spec(RequestBuilder.spec())
                .queryParams(queryParameters)
                .when()
                .get("/events");
    }

    public Response getEvent(int eventId) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", eventId)
                .when()
                .get("/events/{id}");
    }

    public Response createEvent(EventPayload event) {
        return given()
                .spec(RequestBuilder.spec())
                .body(event.toRequestBody())
                .when()
                .post("/events");
    }

    public Response createEvent(Map<String, ?> event) {
        return given()
                .spec(RequestBuilder.spec())
                .body(event)
                .when()
                .post("/events");
    }

    public Response updateEvent(int eventId, EventPayload event) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", eventId)
                .body(event.toRequestBody())
                .when()
                .put("/events/{id}");
    }

    public Response updateEvent(int eventId, Map<String, ?> event) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", eventId)
                .body(event)
                .when()
                .put("/events/{id}");
    }

    public Response deleteEvent(int eventId) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", eventId)
                .when()
                .delete("/events/{id}");
    }
}
