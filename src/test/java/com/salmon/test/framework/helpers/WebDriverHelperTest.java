package com.salmon.test.framework.helpers;

import org.openqa.selenium.edge.EdgeOptions;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

public class WebDriverHelperTest {

    @Test
    public void driverIsNotStartedUntilRequested() {
        assertFalse(WebDriverHelper.hasWebDriver());
        assertThrows(IllegalStateException.class, WebDriverHelper::getWebDriver);
    }

    @Test
    public void headlessLinuxEdgeOptionsIncludeCiStartupFlags() {
        EdgeOptions options = WebDriverHelper.createEdgeOptions(true, true);
        Map<?, ?> edgeOptions = (Map<?, ?>) options.asMap().get("ms:edgeOptions");
        List<?> arguments = (List<?>) edgeOptions.get("args");

        assertTrue(arguments.contains("--headless=new"));
        assertTrue(arguments.contains("--no-sandbox"));
        assertTrue(arguments.contains("--disable-dev-shm-usage"));
    }

    @Test
    public void headlessNonLinuxEdgeOptionsKeepDefaultSandbox() {
        EdgeOptions options = WebDriverHelper.createEdgeOptions(true, false);
        Map<?, ?> edgeOptions = (Map<?, ?>) options.asMap().get("ms:edgeOptions");
        List<?> arguments = (List<?>) edgeOptions.get("args");

        assertTrue(arguments.contains("--headless=new"));
        assertFalse(arguments.contains("--no-sandbox"));
        assertFalse(arguments.contains("--disable-dev-shm-usage"));
    }
}
