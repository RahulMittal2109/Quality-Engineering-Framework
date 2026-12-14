package com.framework.tests.api;

import com.framework.api.services.BookingAPI;
import com.framework.api.services.EventAPI;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BookingAPITest {
    private final BookingAPI bookingAPI = new BookingAPI();
    private final EventAPI eventAPI = new EventAPI();

    @Test(description = "List bookings and verify the paginated response structure.")
    public void listBookingsReturnsPagination() {
        Response response = bookingAPI.listBookings(Map.of("page", 1, "limit", 5));

        Assert.assertEquals(response.statusCode(), 200, "Listing bookings should return HTTP 200.");
        Assert.assertTrue(response.jsonPath().getBoolean("success"), "Booking list should indicate success.");
        List<?> bookings = response.jsonPath().getList("data");
        Assert.assertNotNull(bookings, "Booking list response should include data.");
        Assert.assertTrue(bookings.size() <= 5, "Booking list should respect the requested page size.");
        Assert.assertEquals(response.jsonPath().getInt("pagination.page"), 1,
                "Pagination should report the requested page.");
    }

    @Test(description = "Verify an unknown booking reference returns the documented not-found response.")
    public void unknownBookingReferenceReturnsNotFound() {
        Response response = bookingAPI.getBookingByReference("EVT-NOTFOUND-" + UUID.randomUUID());

        Assert.assertEquals(response.statusCode(), 404, "Unknown booking reference should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found booking response should indicate failure.");
    }

    @Test(description = "Verify an unknown booking ID returns the documented not-found response.")
    public void unknownBookingIdReturnsNotFound() {
        Response response = bookingAPI.getBooking(Integer.MAX_VALUE);

        Assert.assertEquals(response.statusCode(), 404, "Unknown booking ID should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found booking response should indicate failure.");
    }

    @Test(description = "Verify cancelling an unknown booking returns the documented not-found response.")
    public void cancelUnknownBookingReturnsNotFound() {
        Response response = bookingAPI.cancelBooking(Integer.MAX_VALUE);

        Assert.assertEquals(response.statusCode(), 404, "Unknown booking cancellation should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found cancellation response should indicate failure.");
    }

    @Test(description = "Verify an invalid booking payload returns a validation response without creating a booking.")
    public void invalidBookingPayloadIsRejected() {
        Response response = bookingAPI.createBooking(Map.of());

        Assert.assertEquals(response.statusCode(), 400, "Invalid booking payload should return HTTP 400.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Invalid booking response should indicate failure.");
    }

    @Test(description = "Create, retrieve, and cancel a booking against a temporary event on an explicitly enabled local API.")
    public void bookingCanBeCreatedRetrievedAndCancelled() {
        ApiTestGuard.requireLocalMutationTarget();
        Response eventResponse = eventAPI.createEvent(EventAPITest.newEventPayload());
        Assert.assertEquals(eventResponse.statusCode(), 201, "Creating the test event should return HTTP 201.");
        Integer eventId = eventResponse.jsonPath().get("data.id");
        Assert.assertNotNull(eventId, "Created event response should include its ID.");

        Integer bookingId = null;
        try {
            String unique = UUID.randomUUID().toString();
            Map<String, Object> booking = Map.of(
                    "eventId", eventId,
                    "customerName", "API Automation",
                    "customerEmail", "api-test-" + unique + "@example.test",
                    "customerPhone", "0000000000",
                    "quantity", 1);
            Response createResponse = bookingAPI.createBooking(booking);

            Assert.assertEquals(createResponse.statusCode(), 201, "Creating a booking should return HTTP 201.");
            Assert.assertTrue(createResponse.jsonPath().getBoolean("success"),
                    "Created booking response should indicate success.");
            bookingId = createResponse.jsonPath().get("data.id");
            Assert.assertNotNull(bookingId, "Created booking response should include its ID.");
            String bookingReference = createResponse.jsonPath().getString("data.bookingRef");
            Assert.assertNotNull(bookingReference, "Created booking response should include its reference.");

            Response byReference = bookingAPI.getBookingByReference(bookingReference);
            Assert.assertEquals(byReference.statusCode(), 200,
                    "Booking reference lookup should return HTTP 200.");
            Assert.assertEquals(byReference.jsonPath().getInt("data.id"), bookingId.intValue(),
                    "Reference lookup should return the created booking.");

            Response byId = bookingAPI.getBooking(bookingId);
            Assert.assertEquals(byId.statusCode(), 200, "Booking ID lookup should return HTTP 200.");
            Assert.assertEquals(byId.jsonPath().getInt("data.eventId"), eventId.intValue(),
                    "Retrieved booking should belong to the temporary event.");

            Response cancelResponse = bookingAPI.cancelBooking(bookingId);
            Assert.assertEquals(cancelResponse.statusCode(), 200, "Cancelling a booking should return HTTP 200.");
            bookingId = null;
        } finally {
            if (bookingId != null) {
                Response cleanupResponse = bookingAPI.cancelBooking(bookingId);
                Assert.assertEquals(cleanupResponse.statusCode(), 200,
                        "Cleanup should cancel the temporary booking.");
            }
            Response deleteEventResponse = eventAPI.deleteEvent(eventId);
            Assert.assertEquals(deleteEventResponse.statusCode(), 200,
                    "Cleanup should delete the temporary event.");
        }
    }
}
