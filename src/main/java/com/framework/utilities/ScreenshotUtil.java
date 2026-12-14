package com.framework.utilities;

import com.framework.core.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

public class ScreenshotUtil {
    public static String capture() throws IOException {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            throw new IllegalStateException("Cannot capture a screenshot without an active WebDriver");
        }

        Path screenshotDirectory = Path.of("reports", "screenshots");
        Files.createDirectories(screenshotDirectory);
        Path screenshot = screenshotDirectory.resolve(
                "failure-" + Instant.now().toEpochMilli() + "-" + UUID.randomUUID() + ".png");
        Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(), screenshot);
        return screenshot.toString();
    }
}
