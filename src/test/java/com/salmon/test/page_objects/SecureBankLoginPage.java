package com.salmon.test.page_objects;

import com.salmon.test.framework.PageObject;
import com.salmon.test.framework.helpers.UrlBuilder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class SecureBankLoginPage extends PageObject {
    private static final String LOGIN_PATH = "/bank/login";

    private final By usernameInput = By.cssSelector("[data-testid='login-username-input']");
    private final By passwordInput = By.cssSelector("[data-testid='login-password-input']");
    private final By submitButton = By.cssSelector("[data-testid='login-submit-btn']");
    private final By authenticationAlert = By.cssSelector("[role='alert']");

    public void open() {
        getWebDriver().navigate().to(UrlBuilder.createUrl(LOGIN_PATH).toString());
        waitForExpectedElement(usernameInput);
    }

    public void signIn(String username, String password) {
        WebElement usernameField = waitForExpectedElement(usernameInput);
        usernameField.clear();
        usernameField.sendKeys(username);

        WebElement passwordField = waitForExpectedElement(passwordInput);
        passwordField.clear();
        passwordField.sendKeys(password);

        waitForElementDisplayedAndClickable(submitButton).click();
    }

    public boolean isSignInFormDisplayed() {
        return isElementPresent(usernameInput) && isElementPresent(submitButton);
    }

    public String getAuthenticationAlert() {
        return waitForExpectedElement(authenticationAlert).getText().trim();
    }
}
