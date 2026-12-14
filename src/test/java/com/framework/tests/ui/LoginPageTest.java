package com.framework.tests.ui;

import com.framework.core.BaseTest;
import com.framework.core.ConfigReader;
import com.framework.core.DriverFactory;
import com.framework.pages.HomePage;
import com.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginPageTest extends BaseTest {
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void setUp() {
        DriverFactory.initializeDriver();
        loginPage = new LoginPage(DriverFactory.getDriver());
        homePage = new HomePage(DriverFactory.getDriver());
    }

    @AfterMethod
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @Test(priority = 1, enabled = true, testName = "Login With Valid Credentials")
    public void verifyLogin() throws InterruptedException {
        String username = ConfigReader.get("username");
        String password = ConfigReader.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()
                || username.startsWith("${")
                || password.startsWith("${")) {
            throw new SkipException("Set username and password system properties or environment variables");
        }

        DriverFactory.getDriver().get(ConfigReader.get("app.url") + "/login");
        loginPage.login(username, password);
        Assert.assertTrue(homePage.verifyLogoutLink(), "Logout Link Not Present.");
    }

    @Test(priority = 2, enabled = true, testName = "Verify Error Message For Invalid Credentials")
    public void verifyErrorForInvalidCredentials() {
        String username = ConfigReader.get("invalidusername");
        String password = ConfigReader.get("invalidpassword");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SkipException("Set invalidusername and invalidpassword in config.properties");
        }

        DriverFactory.getDriver().get(ConfigReader.get("app.url") + "/login");
        loginPage.login(username, password);
        String errorMessage = loginPage.getLoginErrorMessage();
        Assert.assertFalse(errorMessage.isBlank(), "Invalid login should display an error message.");
    }

}
