package com.salmon.test.framework;

import com.salmon.test.framework.helpers.WebDriverHelper;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class PageObject {
    protected WebDriverWait wait;
    protected WebDriver webDriver;

    private static final long DRIVER_WAIT_TIME = 10;
    private static final Logger LOG = LoggerFactory.getLogger(PageObject.class);

    public PageObject() {
    }

    public String getCurrentUrl() {
        return getWebDriver().getCurrentUrl();
    }

    public String getCurrentPageTitle() {
        return getWebDriver().getTitle();
    }

    protected WebDriver getWebDriver() {
        if (webDriver == null) {
            webDriver = WebDriverHelper.getWebDriver();
        }
        return webDriver;
    }

    protected WebDriverWait getWait() {
        if (wait == null) {
            wait = new WebDriverWait(getWebDriver(), Duration.ofSeconds(DRIVER_WAIT_TIME));
        }
        return wait;
    }

    public WebElement waitForExpectedElement(final By by) {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public WebElement waitForExpectedElement(final By by, long waitTimeInSeconds) {
        WebDriverWait customWait = new WebDriverWait(getWebDriver(), Duration.ofSeconds(waitTimeInSeconds));
        return customWait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected boolean isElementPresent(final By by) {
        try {
            new WebDriverWait(getWebDriver(), Duration.ofSeconds(DRIVER_WAIT_TIME))
                .until(ExpectedConditions.presenceOfElementLocated(by));
        } catch (TimeoutException exception) {
            LOG.info(exception.getMessage());
            return false;
        }
        return true;
    }

    public WebElement waitForElementDisplayedAndClickable(By by) {
        waitForExpectedElement(by);
        return new WebDriverWait(getWebDriver(), Duration.ofSeconds(DRIVER_WAIT_TIME))
                .until(ExpectedConditions.elementToBeClickable(by));
    }

    protected boolean waitForElementToDisappear(By by) {
        return new WebDriverWait(getWebDriver(), Duration.ofSeconds(DRIVER_WAIT_TIME))
                .until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public WebDriver getBrowserByPageTitle(String pageTitle) {
        for (String windowHandle : getWebDriver().getWindowHandles()) {
            WebDriver candidate = getWebDriver().switchTo().window(windowHandle);
            if (pageTitle.equalsIgnoreCase(candidate.getTitle())) {
                webDriver = candidate;
                return candidate;
            }
        }
        throw new NoSuchWindowException("No browser window has the title: " + pageTitle);
    }

    public void navigateToPreviousPageUsingBrowserBackButton() {
        getWebDriver().navigate().back();
    }

    public void clickWithinElementWithXYCoordinates(WebElement webElement, int x, int y) {
        Actions builder = new Actions(getWebDriver());
        builder.moveToElement(webElement, x, y).click().perform();
    }

    public String getElementByTagNameWithJSExecutor(String tagName) {
        return ((JavascriptExecutor) getWebDriver())
                .executeScript("return window.getComputedStyle(document.getElementsByTagName('" + tagName + "')[0]);")
                .toString();
    }

    public String getElementByQueryJSExecutor(String cssSelector) {
        return ((JavascriptExecutor) getWebDriver())
                .executeScript("return window.getComputedStyle(document.querySelector('" + cssSelector + "'));")
                .toString();
    }
}