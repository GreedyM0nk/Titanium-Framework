package com.salmon.test.framework.helpers;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class LoadPropertiesTest {

    @Test
    public void systemPropertyOverridesClasspathConfiguration() {
        String oldValue = System.getProperty("browser");
        try {
            System.setProperty("browser", "firefox");
            assertEquals(LoadProperties.getProperty("browser", "chrome"), "firefox");
        } finally {
            restoreSystemProperty("browser", oldValue);
        }
    }

    private static void restoreSystemProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
