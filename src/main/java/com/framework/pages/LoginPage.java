package com.framework.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    WebDriver driver;

    public LoginPage(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver,this);
    }

    @FindBy(id=ApplicationLocators.Email)
    WebElement txtEmail;
    @FindBy(id=ApplicationLocators.Password)
    WebElement txtPassword;
    @FindBy(id=ApplicationLocators.LoginButton)
    WebElement btnLogin;
    @FindBy(xpath = "//div[@aria-live='polite']//p")
    WebElement loginErrorMessage;

    /** Verify Login With Valid Credentials **/
    public void login(String email,String password) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(txtEmail)).sendKeys(email);
        wait.until(ExpectedConditions.visibilityOf(txtPassword)).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(btnLogin)).click();
    }

    public String getLoginErrorMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        return wait.until(ExpectedConditions.visibilityOf(loginErrorMessage)).getText();
    }
}