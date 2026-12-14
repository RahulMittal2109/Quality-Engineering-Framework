package com.framework.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DriverFactory {
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static WebDriver initializeDriver() {
        String browser = ConfigReader.get("browser");
        if (browser == null || browser.isBlank()) {
            browser = "chrome";
        }

        WebDriver webDriver = createDriver(browser.toLowerCase(Locale.ROOT));
        driver.set(webDriver);
        driver.get().manage().window().maximize();
        return driver.get();
    }

    private static WebDriver createDriver(String browser) {
        boolean headless = Boolean.parseBoolean(System.getenv("CI"));
        WebDriver localDriver;
        switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                localDriver = createRemoteOrLocal(options, ChromeDriver.class);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                localDriver = createRemoteOrLocal(options, FirefoxDriver.class);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                localDriver = createRemoteOrLocal(options, EdgeDriver.class);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        return localDriver;
    }

    private static WebDriver createRemoteOrLocal(
            org.openqa.selenium.Capabilities options,
            Class<? extends WebDriver> driverType) {
        String browserStackUsername = System.getenv("BROWSERSTACK_USERNAME");
        String browserStackAccessKey = System.getenv("BROWSERSTACK_ACCESS_KEY");
        boolean hasBrowserStackUsername = browserStackUsername != null && !browserStackUsername.isBlank();
        boolean hasBrowserStackAccessKey = browserStackAccessKey != null && !browserStackAccessKey.isBlank();
        if (hasBrowserStackUsername != hasBrowserStackAccessKey) {
            throw new IllegalStateException(
                    "Both BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY must be configured");
        }

        String remoteUrl = System.getenv("SELENIUM_REMOTE_URL");
        if (hasBrowserStackUsername && remoteUrl != null && !remoteUrl.isBlank()) {
            throw new IllegalStateException(
                    "Configure either BrowserStack credentials or SELENIUM_REMOTE_URL, not both");
        }

        if (hasBrowserStackUsername) {
            return createBrowserStackDriver(options, browserStackUsername, browserStackAccessKey);
        }

        if (remoteUrl != null && !remoteUrl.isBlank()) {
            try {
                return new RemoteWebDriver(URI.create(remoteUrl).toURL(), options);
            } catch (MalformedURLException exception) {
                throw new IllegalArgumentException("Invalid SELENIUM_REMOTE_URL", exception);
            }
        }

        if (driverType == ChromeDriver.class) {
            WebDriverManager.chromedriver().setup();
            return new ChromeDriver((ChromeOptions) options);
        }
        if (driverType == FirefoxDriver.class) {
            WebDriverManager.firefoxdriver().setup();
            return new FirefoxDriver((FirefoxOptions) options);
        }
        if (driverType == EdgeDriver.class) {
            WebDriverManager.edgedriver().setup();
            return new EdgeDriver((EdgeOptions) options);
        }
        throw new IllegalArgumentException("Unsupported WebDriver type: " + driverType.getName());
    }

    private static WebDriver createBrowserStackDriver(
            org.openqa.selenium.Capabilities options,
            String username,
            String accessKey) {
        MutableCapabilities capabilities = (MutableCapabilities) options;
        capabilities.setCapability("browserVersion", environmentOrDefault(
                "BROWSERSTACK_BROWSER_VERSION", "latest"));

        Map<String, Object> browserStackOptions = new HashMap<>();
        browserStackOptions.put("userName", username);
        browserStackOptions.put("accessKey", accessKey);
        browserStackOptions.put("projectName", "Quality Engineering Framework");
        browserStackOptions.put("buildName", environmentOrDefault("BROWSERSTACK_BUILD_NAME", "local"));
        browserStackOptions.put("sessionName", "EventHub UI tests");
        capabilities.setCapability("bstack:options", browserStackOptions);

        try {
            URL hubUrl = URI.create("https://hub-cloud.browserstack.com/wd/hub").toURL();
            return new RemoteWebDriver(hubUrl, capabilities);
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Invalid BrowserStack hub URL", exception);
        }
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void quitDriver() {
        WebDriver currentDriver = driver.get();
        if (currentDriver != null) {
            try {
                currentDriver.quit();
            } finally {
                driver.remove();
            }
        }
    }
}