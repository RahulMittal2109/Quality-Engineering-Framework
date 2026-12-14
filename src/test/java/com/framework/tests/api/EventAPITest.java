package com.framework.tests.api;

import com.framework.api.payloads.EventPayload;
import com.framework.api.services.EventAPI;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EventAPITest {
    private final EventAPI eventAPI = new EventAPI();

    @Test(description = "List events and verify the paginated response structure.")
    public void listEventsReturnsPagination() {
        Response response = eventAPI.listEvents(Map.of("page", 1, "limit", 5));

        Assert.assertEquals(response.statusCode(), 200, "Listing events should return HTTP 200.");
        Assert.assertTrue(response.jsonPath().getBoolean("success"), "Event list should indicate success.");
        List<?> events = response.jsonPath().getList("data");
        Assert.assertNotNull(events, "Event list response should include data.");
        Assert.assertTrue(events.size() <= 5, "Event list should respect the requested page size.");
        Assert.assertEquals(response.jsonPath().getInt("pagination.page"), 1,
                "Pagination should report the requested page.");
    }

    @Test(description = "Filter events by a documented category and verify returned events match the filter.")
    public void categoryFilterReturnsMatchingEvents() {
        Response response = eventAPI.listEvents(Map.of("category", "Conference", "limit", 5));

        Assert.assertEquals(response.statusCode(), 200, "Filtering events should return HTTP 200.");
        Assert.assertTrue(response.jsonPath().getBoolean("success"), "Filtered event list should indicate success.");
        List<Map<String, Object>> events = response.jsonPath().getList("data");
        Assert.assertNotNull(events, "Filtered response should include an event list.");
        for (Map<String, Object> event : events) {
            Assert.assertEquals(event.get("category"), "Conference",
                    "Every returned event should match the requested category.");
        }
    }

    @Test(description = "Verify an unknown event ID returns the documented not-found response.")
    public void unknownEventReturnsNotFound() {
        Response response = eventAPI.getEvent(Integer.MAX_VALUE);

        Assert.assertEquals(response.statusCode(), 404, "Unknown event should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found event response should indicate failure.");
    }

    @Test(description = "Retrieve an event from the list and verify the event detail endpoint.")
    public void existingEventCanBeRetrieved() {
        Response listResponse = eventAPI.listEvents(Map.of("page", 1, "limit", 1));
        Assert.assertEquals(listResponse.statusCode(), 200, "Listing events should return HTTP 200.");
        List<Map<String, Object>> events = listResponse.jsonPath().getList("data");
        if (events == null || events.isEmpty()) {
            throw new SkipException("No events are available for the event-detail read test.");
        }

        int eventId = ((Number) events.get(0).get("id")).intValue();
        Response detailResponse = eventAPI.getEvent(eventId);

        Assert.assertEquals(detailResponse.statusCode(), 200, "Existing event should return HTTP 200.");
        Assert.assertTrue(detailResponse.jsonPath().getBoolean("success"),
                "Event detail response should indicate success.");
        Assert.assertEquals(detailResponse.jsonPath().getInt("data.id"), eventId,
                "Event detail response should match the requested ID.");
    }

    @Test(description = "Verify an invalid event payload returns a validation response without creating an event.")
    public void invalidEventPayloadIsRejected() {
        Response response = eventAPI.createEvent(Map.of());

        Assert.assertEquals(response.statusCode(), 400, "Invalid event payload should return HTTP 400.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Invalid event response should indicate failure.");
    }

    @Test(description = "Verify updating an unknown event returns the documented not-found response.")
    public void updateUnknownEventReturnsNotFound() {
        Response response = eventAPI.updateEvent(Integer.MAX_VALUE, newEventPayload());

        Assert.assertEquals(response.statusCode(), 404, "Unknown event update should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found update response should indicate failure.");
    }

    @Test(description = "Verify deleting an unknown event returns the documented not-found response.")
    public void deleteUnknownEventReturnsNotFound() {
        Response response = eventAPI.deleteEvent(Integer.MAX_VALUE);

        Assert.assertEquals(response.statusCode(), 404, "Unknown event delete should return HTTP 404.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Not-found delete response should indicate failure.");
    }

    @Test(description = "Create, update, retrieve, and delete an event on an explicitly enabled local API.")
    public void eventCanBeCreatedUpdatedRetrievedAndDeleted() {
        ApiTestGuard.requireLocalMutationTarget();
        EventPayload event = newEventPayload();
        Response createResponse = eventAPI.createEvent(event);

        Assert.assertEquals(createResponse.statusCode(), 201, "Creating an event should return HTTP 201.");
        Assert.assertTrue(createResponse.jsonPath().getBoolean("success"),
                "Created event response should indicate success.");
        Integer eventId = createResponse.jsonPath().get("data.id");
        Assert.assertNotNull(eventId, "Created event response should include its ID.");

        try {
            String updatedTitle = "Updated " + event.title();
            event = event.withTitle(updatedTitle);

            Response updateResponse = eventAPI.updateEvent(eventId, event);
            Assert.assertEquals(updateResponse.statusCode(), 200, "Updating an event should return HTTP 200.");
            Assert.assertEquals(updateResponse.jsonPath().getString("data.title"), updatedTitle,
                    "Updated event should contain the changed title.");

            Response getResponse = eventAPI.getEvent(eventId);
            Assert.assertEquals(getResponse.statusCode(), 200, "Retrieving an event should return HTTP 200.");
            Assert.assertEquals(getResponse.jsonPath().getString("data.title"), updatedTitle,
                    "Retrieved event should contain the updated title.");
        } finally {
            Response deleteResponse = eventAPI.deleteEvent(eventId);
            Assert.assertEquals(deleteResponse.statusCode(), 200, "Deleting the test event should return HTTP 200.");
        }
    }

    static EventPayload newEventPayload() {
        return new EventPayload(
                "API automation event " + UUID.randomUUID(),
                "Temporary event created by the local API integration test.",
                "Workshop",
                "Automation Test Venue",
                "Automation Test City",
                Instant.now().plus(30, ChronoUnit.DAYS).toString(),
                1,
                5,
                null);
    }
}
