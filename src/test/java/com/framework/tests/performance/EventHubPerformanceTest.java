package com.framework.tests.performance;

import org.testng.SkipException;
import org.testng.annotations.Test;

public class EventHubPerformanceTest extends EventHubPerformanceSupport {
    @Test(description = "PERF-LOGIN: Measure sequential valid login response latency under normal conditions.")
    public void loginNormalPerformance() {
        PerformanceLoadGuard.requireApprovedLocalTarget(false);
        PerformanceLoadGuard.Credentials credentials = PerformanceLoadGuard.credentials();
        LoadTestRunner.Result result = LoadTestRunner.runSequential(
                "Login", NORMAL_ITERATIONS, () -> login(credentials));
        publishAndAssert(result);
    }

    @Test(description = "PERF-EVENT-CREATE: Measure event creation latency and remove every temporary event.")
    public void eventCreationNormalPerformance() {
        PerformanceLoadGuard.requireApprovedLocalTarget(true);
        LoadTestRunner.Result result = LoadTestRunner.runSequential(
                "Events Creation", NORMAL_ITERATIONS, () -> createAndDeleteEvent(10));
        publishAndAssert(result);
    }

    @Test(description = "PERF-BOOKING-CANCEL: Measure booking cancellation latency and clean up its event.")
    public void bookingCancellationNormalPerformance() {
        PerformanceLoadGuard.requireApprovedLocalTarget(true);
        int eventId = createEvent(NORMAL_ITERATIONS + 1);
        LoadTestRunner.Result result;
        try {
            result = LoadTestRunner.runSequential("Cancel Booking", NORMAL_ITERATIONS, () -> {
                int bookingId = createBooking(eventId);
                return cancelBooking(bookingId);
            });
        } finally {
            deleteEvent(eventId);
        }
        publishAndAssert(result);
    }

    @Test(description = "PERF-BOOKING-UPDATE: The published EventHub API has no update-booking endpoint.")
    public void bookingUpdatePerformanceIsNotAvailable() {
        throw new SkipException(
                "Not measured: the published OpenAPI specification has no update-booking operation or endpoint.");
    }
}
