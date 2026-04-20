package com.periplus.qa.driver;

import com.periplus.qa.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Factory that builds a fresh {@link WebDriver} per request. Selenium Manager
 * (bundled with Selenium 4.6+) handles driver binaries, so no external driver
 * manager is required.
 */
public final class DriverFactory {

    private DriverFactory() {}

    public static WebDriver create(BrowserType type, boolean headless) {
        WebDriver driver = switch (type) {
            case CHROME -> new ChromeDriver(chromeOptions(headless));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(headless));
            case EDGE -> new EdgeDriver(edgeOptions(headless));
        };
        configure(driver);
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        // EAGER returns control once DOMContentLoaded fires. The Periplus
        // homepage is heavy (~4 MB), so the default NORMAL strategy regularly
        // trips the renderer message timeout.
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--disable-notifications",
                "--disable-popup-blocking",
                "--disable-infobars",
                "--remote-allow-origins=*",
                "--window-size=1920,1080");
        if (headless) {
            options.addArguments("--headless=new", "--disable-gpu");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--disable-notifications", "--window-size=1920,1080");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static void configure(WebDriver driver) {
        ConfigReader cfg = ConfigReader.get();
        driver.manage().window().setSize(new Dimension(1920, 1080));
        driver.manage().timeouts().pageLoadTimeout(cfg.pageLoadTimeout());
        driver.manage().timeouts().scriptTimeout(java.time.Duration.ofSeconds(60));
        // Implicit waits intentionally left at 0 — we rely on explicit WebDriverWait only,
        // so timing behavior is visible and predictable in the page objects.
    }
}
