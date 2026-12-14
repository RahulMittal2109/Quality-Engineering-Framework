package com.framework.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage {
    WebDriver driver;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath=ApplicationLocators.HomeTab)
    WebElement homeTab;
    @FindBy(xpath=ApplicationLocators.EventTab)
    WebElement EventTab;
    @FindBy(xpath=ApplicationLocators.MyBookingsTab)
    WebElement MyBookingsTab;
    @FindBy(xpath=ApplicationLocators.AdminTab)
    WebElement AdminTab;
    @FindBy(linkText=ApplicationLocators.ManageEventsSubTab)
    WebElement ManageEventsSubTab;
    @FindBy(linkText=ApplicationLocators.ManageBookingsSubTab)
    WebElement ManageBookingsSubTab;
    @FindBy(xpath = ApplicationLocators.LogoutLink)
    WebElement LogoutLink;

    /** Verify Home Tab **/
    public void verifyHomeTab() {
        homeTab.isDisplayed();
    }
    public void clickHomeTab() {
        homeTab.click();
    }

    /** Verify Event Tab **/
    public void verifyEventTab() {
        EventTab.isDisplayed();
    }
    public void clickEventTab() {
        EventTab.click();
    }

    /** Verify MyBookings Tab **/
    public void verifyMyBookingsTab() {
        MyBookingsTab.isDisplayed();
    }
    public void clickMyBookingsTab() {
        MyBookingsTab.click();
    }

    /** Verify Admin Tab **/
    public void verifyAdminTab() {
        AdminTab.isDisplayed();
    }
    public void clickAdminTab() {
        AdminTab.click();
    }
    public void verifyManageEventsSubTab() {
        ManageEventsSubTab.isDisplayed();
    }
    public void clickManageEventsSubTab() {
        ManageEventsSubTab.click();
    }
    public void verifyManageBookingsSubTab() {
        ManageBookingsSubTab.isDisplayed();
    }
    public void clickManageBookingsSubTab() {
        ManageBookingsSubTab.click();
    }

    /** Verify Logout **/
    public boolean verifyLogoutLink() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        return wait.until(ExpectedConditions.visibilityOf(LogoutLink)).isDisplayed();
    }
    public void clickLogoutLink() {
        LogoutLink.click();
    }

    /** Title **/
    public String getTitle() {
        return driver.getTitle();
    }

}
