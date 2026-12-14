package com.framework.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtentManager {
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();
    private static final ExtentReports REPORTS = createReports();

    private ExtentManager() {
    }

    private static ExtentReports createReports() {
        try {
            Path reportPath = Path.of("reports", "ExtentReport.html");
            Files.createDirectories(reportPath.getParent());
            ExtentReports reports = new ExtentReports();
            reports.attachReporter(new ExtentSparkReporter(reportPath.toString()));
            return reports;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public static void startTest(String name) {
        CURRENT_TEST.set(REPORTS.createTest(name));
    }

    public static void startTest(String name, String description) {
        CURRENT_TEST.set(REPORTS.createTest(name, description));
    }

    public static ExtentTest getTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is active on this thread");
        }
        return test;
    }

    public static void removeTest() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        REPORTS.flush();
    }
}
