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

public class HomePageTest extends BaseTest {
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void initializePages() {
        loginPage = new LoginPage(DriverFactory.getDriver());
        homePage = new HomePage(DriverFactory.getDriver());
    }

    @Test(
            dataProvider = "validUserData",
            dataProviderClass = LoginDataProvider.class,
            description = "Authenticate with each ValidUser worksheet row and verify the home page title.")
    public void verifyTitleOfHomePage(String sheetName, int rowIndex) throws IOException {
        String[] credentials = LoginDataProvider.credentialsAt(sheetName, rowIndex);
        DriverFactory.getDriver().get(ConfigReader.get("app.url") + "/login");
        loginPage.login(credentials[0], credentials[1]);
        Assert.assertEquals(homePage.getTitle(), "EventHub — Discover & Book Events",
                "Home page title does not match.");
    }
}
