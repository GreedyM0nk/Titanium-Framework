package com.salmon.test.framework.helpers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

/**
 * Utility class for building URLs and URIs for site and API endpoints.
 * Loads base and API URLs from environment.properties.
 */
public class UrlBuilder {
    private static final Logger LOG = LoggerFactory.getLogger(UrlBuilder.class);

    /**
     * Navigates the WebDriver to the home page using the site.url property.
     */
    public static void startAtHomePage() {
        WebDriverHelper.getWebDriver().navigate().to(requiredBaseUri("site.url").toString());
    }

    /**
     * Returns the API URL for a given endpoint.
     * @param endpoint the API endpoint path
     * @return the full API URL
     */
    public static URL getApiUrlForEndPoint(String endpoint) {
        return createApiUrl(endpoint);
    }

    /**
     * Returns the base path URI for the site.
     * @return the base site URI, or null if not configured
     */
    public static URI getBasePathURI() {
        return requiredBaseUri("site.url");
    }

    /**
     * Gets a property value from the run configuration.
     * @param applicationUrl the property key
     * @return the property value, or null if missing
     */
    public static String getUrl(String applicationUrl) {
        String value = LoadProperties.getProperty(applicationUrl, null);
        if (value == null || value.isEmpty()) {
            LOG.warn("{} property is missing or empty in environment.properties", applicationUrl);
        }
        return value;
    }

    /**
     * Creates an API URL for the given endpoint.
     * @param endpoint the API endpoint path
     * @return the full API URL
     */
    public static URL createApiUrl(String endpoint) {
        return resolveUrl("api.url", endpoint);
    }

    /**
     * Creates a site URL for the given path.
     * @param path the site path
     * @return the full site URL
     */
    public static URL createUrl(String path) {
        try {
            return requiredBaseUri("site.url").resolve(path).toURL();
        } catch (IllegalArgumentException | java.net.MalformedURLException e) {
            throw new IllegalArgumentException("Invalid site path URL: " + path, e);
        }
    }

    private static URL resolveUrl(String baseProperty, String endpoint) {
        try {
            return requiredBaseUri(baseProperty).resolve(endpoint).toURL();
        } catch (IllegalArgumentException | java.net.MalformedURLException e) {
            throw new IllegalArgumentException("Invalid URL for endpoint: " + endpoint, e);
        }
    }

    private static URI requiredBaseUri(String property) {
        String value = LoadProperties.getProperty(property, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required URL property is missing: " + property);
        }
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException("URL property must use HTTP or HTTPS: " + property);
            }
            return uri;
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL property: " + property, e);
        }
    }
}
