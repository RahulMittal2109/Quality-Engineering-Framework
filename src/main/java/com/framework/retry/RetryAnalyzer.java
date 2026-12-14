package com.framework.retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.atomic.AtomicInteger;

public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int MAX_RETRIES = 2;
    private final AtomicInteger retryCount = new AtomicInteger();

    @Override
    public boolean retry(ITestResult result) {
        int currentCount = retryCount.get();
        return currentCount < MAX_RETRIES
                && retryCount.compareAndSet(currentCount, currentCount + 1);
    }
}
