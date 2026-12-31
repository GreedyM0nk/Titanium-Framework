package com.salmon.test.framework.helpers;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WebDriverHelper {
    private static final Logger LOG = LoggerFactory.getLogger(WebDriverHelper.class);
    private static final Dimension BROWSER_WINDOW_SIZE = new Dimension(1280, 1024);
    private static final ThreadLocal<WebDriver> DRIVERS = new ThreadLocal<>();

    private WebDriverHelper() {
    }

    public static WebDriver startWebDriver() {
        if (DRIVERS.get() != null) {
            throw new IllegalStateException("A WebDriver is already running on this scenario thread.");
        }

        String browser = LoadProperties.getProperty("browser", "chrome");
        boolean headless = isHeadlessModeEnabled();
        WebDriver driver;
        switch (browser.toLowerCase(java.util.Locale.ROOT)) {
            case "chrome": {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                driver = new ChromeDriver(options);
                break;
            }
            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
                break;
            }
            case "edge": {
                EdgeOptions options = createEdgeOptions(headless, isLinux());
                driver = new EdgeDriver(options);
                break;
            }
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        try {
            driver.manage().window().setSize(BROWSER_WINDOW_SIZE);
            DRIVERS.set(driver);
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
        LOG.info("Started {} browser for scenario thread {}", browser, Thread.currentThread().getName());
        return driver;
    }

    static EdgeOptions createEdgeOptions(boolean headless, boolean linux) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
            if (linux) {
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
            }
        }
        return options;
    }

    private static boolean isLinux() {
        return System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("linux");
    }

    private static boolean isHeadlessModeEnabled() {
        String value = LoadProperties.getProperty("browser.headless", "false").trim();
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("browser.headless must be set to true or false.");
    }

    public static WebDriver getWebDriver() {
        WebDriver driver = DRIVERS.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver is active on this scenario thread.");
        }
        return driver;
    }

    public static boolean hasWebDriver() {
        return DRIVERS.get() != null;
    }

    public static void quitWebDriver() {
        WebDriver driver = DRIVERS.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVERS.remove();
        }
    }
}
