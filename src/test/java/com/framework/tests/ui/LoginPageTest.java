package com.framework.tests.ui;

import com.framework.core.BaseTest;
import com.framework.core.ConfigReader;
import com.framework.core.DriverFactory;
import com.framework.dataprovider.LoginDataProvider;
import com.framework.pages.HomePage;
import com.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

public class LoginPageTest extends BaseTest {
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void initializePages() {
        loginPage = new LoginPage(DriverFactory.getDriver());
        homePage = new HomePage(DriverFactory.getDriver());
    }

    @Test(
            priority = 1,
            dataProvider = "validUserData",
            dataProviderClass = LoginDataProvider.class,
            testName = "Login With Valid Credentials",
            description = "Authenticate with a credential row from the ValidUser worksheet and verify logout is available.")
    public void verifyLogin(String sheetName, int rowIndex) throws IOException {
        String[] credentials = LoginDataProvider.credentialsAt(sheetName, rowIndex);
        DriverFactory.getDriver().get(ConfigReader.get("app.url") + "/login");
        loginPage.login(credentials[0], credentials[1]);
        Assert.assertTrue(homePage.verifyLogoutLink(), "Logout Link Not Present.");
    }

    @Test(
            priority = 2,
            dataProvider = "invalidUserData",
            dataProviderClass = LoginDataProvider.class,
            testName = "Verify Error Message For Invalid Credentials",
            description = "Submit a credential row from the InvalidUser worksheet and verify an error is displayed.")
    public void verifyErrorForInvalidCredentials(String sheetName, int rowIndex) throws IOException {
        String[] credentials = LoginDataProvider.credentialsAt(sheetName, rowIndex);
        DriverFactory.getDriver().get(ConfigReader.get("app.url") + "/login");
        loginPage.login(credentials[0], credentials[1]);
        String errorMessage = loginPage.getLoginErrorMessage();
        Assert.assertFalse(errorMessage.isBlank(), "Invalid login should display an error message.");
    }

}
