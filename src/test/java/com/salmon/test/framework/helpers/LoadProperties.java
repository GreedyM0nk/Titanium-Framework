package com.salmon.test.framework.helpers;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class LoadProperties {
    private static final String DEFAULT_CONFIG = "environment.properties";
    private static volatile Properties runProps = loadProperties(DEFAULT_CONFIG);

    private LoadProperties() {
    }

    public static synchronized void loadRunConfigProps(String configPropertyFileLocation) {
        runProps = loadProperties(configPropertyFileLocation);
    }

    private static Properties loadProperties(String configPropertyFileLocation) {
        Properties properties = new Properties();
        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(configPropertyFileLocation)) {
            if (inputStream == null) {
                throw new IllegalStateException("Properties file not found: " + configPropertyFileLocation);
            }
            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load properties from " + configPropertyFileLocation, e);
        }
    }

    public static String getProperty(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null) {
            return systemValue;
        }

        String environmentValue = System.getenv(environmentKey(key));
        if (environmentValue == null) {
            environmentValue = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (environmentValue != null) {
            return environmentValue;
        }

        String configuredValue = runProps.getProperty(key);
        return configuredValue == null ? defaultValue : configuredValue;
    }

    private static String environmentKey(String key) {
        return "SALMON_" + key.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "_");
    }

    public static Properties getRunProps() {
        Properties copy = new Properties();
        for (String key : runProps.stringPropertyNames()) {
            copy.setProperty(key, getProperty(key, runProps.getProperty(key)));
        }
        return copy;
    }
}