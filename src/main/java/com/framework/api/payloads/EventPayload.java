package com.framework.api.payloads;

import java.util.LinkedHashMap;
import java.util.Map;

public record EventPayload(
        String title,
        String description,
        String category,
        String venue,
        String city,
        String eventDate,
        Number price,
        int totalSeats,
        String imageUrl) {

    public Map<String, Object> toRequestBody() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", title);
        body.put("description", description);
        body.put("category", category);
        body.put("venue", venue);
        body.put("city", city);
        body.put("eventDate", eventDate);
        body.put("price", price);
        body.put("totalSeats", totalSeats);
        if (imageUrl != null && !imageUrl.isBlank()) {
            body.put("imageUrl", imageUrl);
        }
        return body;
    }

    public EventPayload withTitle(String updatedTitle) {
        return new EventPayload(updatedTitle, description, category, venue, city, eventDate, price, totalSeats,
                imageUrl);
    }
}
