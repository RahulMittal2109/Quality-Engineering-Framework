package com.framework.tests.performance;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class LoadTestRunner {
    private static final Logger LOGGER = LogManager.getLogger(LoadTestRunner.class);

    private LoadTestRunner() {
    }

    public static Result runSequential(String module, int iterations, Operation operation) {
        List<Long> latencies = new ArrayList<>();
        AtomicInteger failures = new AtomicInteger();
        long startNanos = System.nanoTime();

        for (int iteration = 0; iteration < iterations; iteration++) {
            executeOne(module, operation, latencies, failures);
        }

        return result(module, "Normal", iterations, failures.get(), latencies, startNanos);
    }

    public static Result runConcurrent(String module, int users, int iterationsPerUser, Operation operation)
            throws Exception {
        int attempts = users * iterationsPerUser;
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger failures = new AtomicInteger();
        CountDownLatch ready = new CountDownLatch(users);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(users);
        List<Future<?>> workers = new ArrayList<>();

        try {
            for (int user = 0; user < users; user++) {
                workers.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    for (int iteration = 0; iteration < iterationsPerUser; iteration++) {
                        executeOne(module, operation, latencies, failures);
                    }
                    return null;
                }));
            }

            if (!ready.await(30, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Load workers did not become ready in time.");
            }
            long startNanos = System.nanoTime();
            start.countDown();
            for (Future<?> worker : workers) {
                worker.get(2, TimeUnit.MINUTES);
            }
            return result(module, "Peak", attempts, failures.get(), latencies, startNanos);
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private static void executeOne(String module, Operation operation, List<Long> latencies,
                                   AtomicInteger failures) {
        try {
            long latency = operation.execute();
            if (latency < 0) {
                throw new IllegalStateException("Request latency cannot be negative.");
            }
            latencies.add(latency);
        } catch (Exception exception) {
            failures.incrementAndGet();
            LOGGER.warn("{} request failed: {}", module, exception.getClass().getSimpleName());
        }
    }

    private static Result result(String module, String condition, int attempts, int failures,
                                 List<Long> latencies, long startNanos) {
        long durationMillis = Math.max(1, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos));
        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        double average = sorted.stream().mapToLong(Long::longValue).average().orElse(0);
        double p95 = sorted.isEmpty() ? 0 : sorted.get((int) Math.ceil(sorted.size() * 0.95) - 1);
        long minimum = sorted.isEmpty() ? 0 : sorted.get(0);
        long maximum = sorted.isEmpty() ? 0 : sorted.get(sorted.size() - 1);
        double throughput = sorted.size() * 1000.0 / durationMillis;
        Result result = new Result(module, condition, attempts, failures, durationMillis, average,
                p95, minimum, maximum, throughput);

        LOGGER.info("{} {} results: attempts={}, failures={}, duration={} ms, avg={} ms, p95={} ms, "
                        + "errorRate={}%, throughput={} requests/sec",
                module, condition, attempts, failures, durationMillis, round(average), round(p95),
                round(result.errorRatePercent()),
                round(throughput));
        return result;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @FunctionalInterface
    public interface Operation {
        long execute() throws Exception;
    }

    public record Result(String module, String condition, int attempts, int failures, long durationMillis,
                         double averageMillis, double p95Millis, long minimumMillis, long maximumMillis,
                         double throughputPerSecond) {
        public double errorRatePercent() {
            return attempts == 0 ? 0 : failures * 100.0 / attempts;
        }
    }
}
