package com.salmon.test.framework.helpers;

import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;

public class WebDriverHelperTest {

    @Test
    public void driverIsNotStartedUntilRequested() {
        assertFalse(WebDriverHelper.hasWebDriver());
        assertThrows(IllegalStateException.class, WebDriverHelper::getWebDriver);
    }
}
