package com.salmon.test.framework.helpers.screenshot_helper;

import com.salmon.test.framework.helpers.WebDriverHelper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScreenshotHook {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotHook.class);

    @Before("@gui")
    public void startBrowser() {
        WebDriverHelper.startWebDriver();
    }

    @After("@gui")
    public void embedScreenshot(Scenario scenario) {
        try {
            if (scenario.isFailed() && WebDriverHelper.hasWebDriver()) {
                scenario.attach(WebDriverHelper.getWebDriver().getCurrentUrl(), "text/plain", "Current URL");
                byte[] screenShot = ((TakesScreenshot) WebDriverHelper.getWebDriver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenShot, "image/png", "Failure Screenshot");
            }

        } catch (WebDriverException | ClassCastException wde) {
            LOG.error("Screenshot capture failed: {}", wde.getMessage());
        } finally {
            WebDriverHelper.quitWebDriver();
        }
    }
}
