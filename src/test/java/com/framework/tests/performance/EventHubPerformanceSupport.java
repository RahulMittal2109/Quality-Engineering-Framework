package com.framework.tests.performance;

import com.framework.api.payloads.EventPayload;
import com.framework.api.services.AuthAPI;
import com.framework.api.services.BookingAPI;
import com.framework.api.services.EventAPI;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

abstract class EventHubPerformanceSupport {
    protected static final int NORMAL_ITERATIONS = 5;
    protected static final int PEAK_VIRTUAL_USERS = 5;
    protected static final int PEAK_ITERATIONS_PER_USER = 3;

    protected final AuthAPI authAPI = new AuthAPI();
    protected final EventAPI eventAPI = new EventAPI();
    protected final BookingAPI bookingAPI = new BookingAPI();

    @BeforeSuite(alwaysRun = true)
    public void initializePerformanceReports() {
        PerformanceLoadReport.initialize();
    }

    protected long login(PerformanceLoadGuard.Credentials credentials) {
        Response response = authAPI.login(credentials.email(), credentials.password());
        requireStatus(response, 200);
        return response.getTimeIn(TimeUnit.MILLISECONDS);
    }

    protected long createAndDeleteEvent(int seats) {
        Response createResponse = eventAPI.createEvent(eventPayload(seats));
        requireStatus(createResponse, 201);
        int eventId = requiredId(createResponse, "data.id");
        long responseTime = createResponse.getTimeIn(TimeUnit.MILLISECONDS);
        Response deleteResponse = eventAPI.deleteEvent(eventId);
        requireStatus(deleteResponse, 200);
        return responseTime;
    }

    protected int createEvent(int seats) {
        Response response = eventAPI.createEvent(eventPayload(seats));
        requireStatus(response, 201);
        return requiredId(response, "data.id");
    }

    protected int createBooking(int eventId) {
        String unique = UUID.randomUUID().toString();
        Map<String, Object> booking = Map.of(
                "eventId", eventId,
                "customerName", "Performance Test",
                "customerEmail", "perf-test-" + unique + "@example.test",
                "customerPhone", "0000000000",
                "quantity", 1);
        Response response = bookingAPI.createBooking(booking);
        requireStatus(response, 201);
        return requiredId(response, "data.id");
    }

    protected long cancelBooking(int bookingId) {
        Response response = bookingAPI.cancelBooking(bookingId);
        requireStatus(response, 200);
        return response.getTimeIn(TimeUnit.MILLISECONDS);
    }

    protected void deleteEvent(int eventId) {
        Response response = eventAPI.deleteEvent(eventId);
        requireStatus(response, 200);
    }

    protected void publishAndAssert(LoadTestRunner.Result result) {
        PerformanceLoadReport.publish(result);
        Assert.assertEquals(result.failures(), 0,
                result.module() + " requests should all return the documented success status.");
    }

    private EventPayload eventPayload(int seats) {
        return new EventPayload(
                "Perf test " + UUID.randomUUID(),
                "Temporary local performance-test event.",
                "Workshop",
                "Performance Test Venue",
                "Performance Test City",
                Instant.now().plus(30, ChronoUnit.DAYS).toString(),
                1,
                seats,
                null);
    }

    private int requiredId(Response response, String jsonPath) {
        Integer id = response.jsonPath().get(jsonPath);
        if (id == null) {
            throw new IllegalStateException("Successful API response did not contain " + jsonPath + ".");
        }
        return id;
    }

    private void requireStatus(Response response, int expectedStatus) {
        if (response.statusCode() != expectedStatus) {
            throw new IllegalStateException(
                    "Expected HTTP " + expectedStatus + " but received HTTP " + response.statusCode() + ".");
        }
    }
}
