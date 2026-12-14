package com.framework.api.services;

import com.framework.api.requestbuilder.RequestBuilder;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingAPI {
    public Response listBookings(Map<String, ?> queryParameters) {
        return given()
                .spec(RequestBuilder.spec())
                .queryParams(queryParameters)
                .when()
                .get("/bookings");
    }

    public Response createBooking(Map<String, ?> booking) {
        return given()
                .spec(RequestBuilder.spec())
                .body(booking)
                .when()
                .post("/bookings");
    }

    public Response getBookingByReference(String reference) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("ref", reference)
                .when()
                .get("/bookings/ref/{ref}");
    }

    public Response getBooking(int bookingId) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", bookingId)
                .when()
                .get("/bookings/{id}");
    }

    public Response cancelBooking(int bookingId) {
        return given()
                .spec(RequestBuilder.spec())
                .pathParam("id", bookingId)
                .when()
                .delete("/bookings/{id}");
    }
}
