package com.salmon.test.page_objects;

import com.salmon.test.framework.PageObject;
import org.openqa.selenium.By;

public class SecureBankDashboardPage extends PageObject {
    private final By dashboard = By.cssSelector("[data-testid='bank-dashboard-page']");
    private final By welcomeMessage = By.cssSelector("[data-testid='dashboard-welcome-message']");
    private final By signedInUser = By.cssSelector("[data-testid='sidebar-user-info']");

    public boolean isDisplayed() {
        return isElementPresent(dashboard) && isElementPresent(welcomeMessage);
    }

    public String getWelcomeMessage() {
        return waitForExpectedElement(welcomeMessage).getText().trim();
    }

    public String getSignedInUsername() {
        String[] userInfo = waitForExpectedElement(signedInUser).getText().trim().split("\\R");
        return userInfo[userInfo.length - 1].trim();
    }
}
