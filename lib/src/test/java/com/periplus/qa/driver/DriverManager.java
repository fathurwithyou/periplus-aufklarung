package com.periplus.qa.driver;

import com.periplus.qa.config.ConfigReader;
import org.openqa.selenium.WebDriver;

/**
 * Thread-local singleton that owns the current test's {@link WebDriver}.
 * Using a ThreadLocal keeps the pages and tests free of driver-plumbing and
 * makes the suite safe to run with TestNG's parallel modes later on.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {}

    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver has not been initialized on this thread. "
                            + "Did BaseTest#startDriver run?");
        }
        return driver;
    }

    public static void start() {
        if (DRIVER.get() != null) {
            return;
        }
        ConfigReader cfg = ConfigReader.get();
        BrowserType browser = BrowserType.from(cfg.browser());
        DRIVER.set(DriverFactory.create(browser, cfg.headless()));
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
