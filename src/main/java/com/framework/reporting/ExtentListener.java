package com.framework.reporting;

import com.aventstack.extentreports.ExtentTest;
import com.framework.core.DriverFactory;
import com.framework.datadog.DatadogPublisher;
import com.framework.telemetry.TestTelemetry;
import com.framework.utilities.ScreenshotUtil;
import io.qameta.allure.Allure;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtentListener implements ITestListener {
    @Override
    public void onTestStart(ITestResult result) {
        String description = testDescription(result);
        ExtentManager.startTest(result.getMethod().getMethodName(), description);
        ExtentManager.getTest().info("Execution started: " + description);
        TestTelemetry.startTest(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        test.pass("PASS: " + testDescription(result)
                + " Completed successfully in " + executionTimeMillis(result) + " ms.");
        TestTelemetry.finishTest("PASS", null);
        publishMetric(test, result, "PASS");
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        Throwable failure = result.getThrowable();
        String failureType = failure == null ? "unknown error" : failure.getClass().getSimpleName();
        test.fail("FAIL: " + testDescription(result) + " Failed with " + failureType
                + " after " + executionTimeMillis(result) + " ms.");
        if (failure != null) {
            test.fail(failure);
        }
        TestTelemetry.finishTest("FAIL", failure);
        if (DriverFactory.getDriver() != null) {
            try {
                String screenshotPath = ScreenshotUtil.capture();
                test.addScreenCaptureFromPath(screenshotPath);
                try (InputStream screenshot = Files.newInputStream(Path.of(screenshotPath))) {
                    Allure.addAttachment("Failure screenshot", "image/png", screenshot, ".png");
                }
            } catch (IOException exception) {
                test.warning("Unable to capture failure screenshot: " + exception.getMessage());
            }
        }
        publishMetric(test, result, "FAIL");
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        Throwable skipCause = result.getThrowable();
        String skipReason = skipCause == null
                ? "TestNG marked the test as skipped"
                : skipCause.getClass().getSimpleName();
        test.skip("SKIP: " + testDescription(result) + " Skipped because " + skipReason + ".");
        TestTelemetry.finishTest("SKIP", null);
        publishMetric(test, result, "SKIP");
        ExtentManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
        TestTelemetry.shutdown();
    }

    private void publishMetric(ExtentTest test, ITestResult result, String status) {
        if (!DatadogPublisher.isConfigured()) {
            return;
        }
        try {
            DatadogPublisher.publish(result.getMethod().getMethodName(), status);
        } catch (IOException exception) {
            test.warning("Datadog metric submission failed: " + exception.getMessage());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            test.warning("Datadog metric submission was interrupted");
        }
    }

    private String testDescription(ITestResult result) {
        String description = result.getMethod().getDescription();
        return description == null || description.isBlank()
                ? "Execute " + result.getMethod().getMethodName()
                : description;
    }

    private long executionTimeMillis(ITestResult result) {
        return Math.max(0, result.getEndMillis() - result.getStartMillis());
    }
}
