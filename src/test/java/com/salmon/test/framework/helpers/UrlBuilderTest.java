package com.salmon.test.framework.helpers;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

public class UrlBuilderTest {

    @Test
    public void resolvesApiEndpointFromConfiguredBaseUrl() {
        String oldValue = System.getProperty("api.url");
        try {
            System.setProperty("api.url", "https://api.example.test");
            assertEquals(UrlBuilder.createApiUrl("/v1/colors").toString(), "https://api.example.test/v1/colors");
        } finally {
            restoreSystemProperty("api.url", oldValue);
        }
    }

    @Test
    public void rejectsMissingApiBaseUrlExplicitly() {
        String oldValue = System.getProperty("api.url");
        try {
            System.setProperty("api.url", "");
            assertThrows(IllegalStateException.class, () -> UrlBuilder.createApiUrl("/v1/colors"));
        } finally {
            restoreSystemProperty("api.url", oldValue);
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
