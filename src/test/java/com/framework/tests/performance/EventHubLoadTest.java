package com.framework.tests.performance;

import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class EventHubLoadTest extends EventHubPerformanceSupport {
    @Test(description = "LOAD-LOGIN: Measure login latency with five concurrent users and three requests per user.")
    public void loginBoundedPeakLoad() throws Exception {
        PerformanceLoadGuard.requireApprovedLocalTarget(false);
        PerformanceLoadGuard.Credentials credentials = PerformanceLoadGuard.credentials();
        LoadTestRunner.Result result = LoadTestRunner.runConcurrent(
                "Login", PEAK_VIRTUAL_USERS, PEAK_ITERATIONS_PER_USER, () -> login(credentials));
        publishAndAssert(result);
    }

    @Test(description = "LOAD-EVENT-CREATE: Create and clean up events under a bounded five-user peak.")
    public void eventCreationBoundedPeakLoad() throws Exception {
        PerformanceLoadGuard.requireApprovedLocalTarget(true);
        LoadTestRunner.Result result = LoadTestRunner.runConcurrent(
                "Events Creation", PEAK_VIRTUAL_USERS, PEAK_ITERATIONS_PER_USER,
                () -> createAndDeleteEvent(10));
        publishAndAssert(result);
    }

    @Test(description = "LOAD-BOOKING-CANCEL: Cancel pre-created bookings with five concurrent users.")
    public void bookingCancellationBoundedPeakLoad() throws Exception {
        PerformanceLoadGuard.requireApprovedLocalTarget(true);
        int totalBookings = PEAK_VIRTUAL_USERS * PEAK_ITERATIONS_PER_USER;
        int eventId = createEvent(totalBookings + 1);
        LoadTestRunner.Result result;
        try {
            List<Integer> bookingIds = new ArrayList<>(totalBookings);
            for (int booking = 0; booking < totalBookings; booking++) {
                bookingIds.add(createBooking(eventId));
            }
            AtomicInteger nextBooking = new AtomicInteger();
            result = LoadTestRunner.runConcurrent(
                    "Cancel Booking", PEAK_VIRTUAL_USERS, PEAK_ITERATIONS_PER_USER,
                    () -> cancelBooking(bookingIds.get(nextBooking.getAndIncrement())));
        } finally {
            deleteEvent(eventId);
        }
        publishAndAssert(result);
    }

    @Test(description = "LOAD-BOOKING-UPDATE: The published EventHub API has no update-booking endpoint.")
    public void bookingUpdateLoadIsNotAvailable() {
        throw new SkipException(
                "Not measured: the published OpenAPI specification has no update-booking operation or endpoint.");
    }
}
