package com.framework.core;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    public void initializeWebDriver() {
        DriverFactory.initializeDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void closeWebDriver() {
        DriverFactory.quitDriver();
    }
}
