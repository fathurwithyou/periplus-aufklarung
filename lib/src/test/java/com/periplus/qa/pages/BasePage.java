package com.periplus.qa.pages;

import com.periplus.qa.config.ConfigReader;
import com.periplus.qa.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object base. Holds the {@link WebDriver} reference, exposes an
 * {@link WebDriverWait} tuned from config, and groups header interactions
 * (search, cart, sign-in) shared by every page.
 *
 * <p>Every page construction waits for the Periplus preloader overlay to
 * disappear — the skin has a full-screen <code>div.preloader</code> that
 * intercepts clicks until jQuery's {@code window.load} fires.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final ConfigReader config;

    private static final By SEARCH_INPUT =
            By.cssSelector("input#filter_name_desktop, input#filter_name, input[name='filter_name']");
    private static final By CART_BADGE = By.cssSelector("#cart_total, .total-count");
    private static final By PRELOADER = By.cssSelector("div.preloader");

    protected BasePage() {
        this.driver = DriverManager.get();
        this.config = ConfigReader.get();
        this.wait = new WebDriverWait(driver, config.explicitWait());
        waitForPreloader();
    }

    // ── header navigation ────────────────────────────────────────────────

    public SearchResultsPage search(String keyword) {
        WebElement input = waitVisible(SEARCH_INPUT);
        input.clear();
        input.sendKeys(keyword, Keys.ENTER);
        return new SearchResultsPage();
    }

    public LoginPage openLogin() {
        // Direct URL is more reliable than chasing a header link collapsed
        // inside a dropdown on smaller viewports.
        driver.get(config.loginUrl());
        return new LoginPage();
    }

    public CartPage openCart() {
        driver.get(config.cartUrl());
        return new CartPage();
    }

    public int cartBadgeCount() {
        List<WebElement> badges = driver.findElements(CART_BADGE);
        for (WebElement badge : badges) {
            if (!badge.isDisplayed()) continue;
            String text = badge.getText().replaceAll("\\D+", "");
            if (!text.isEmpty()) return Integer.parseInt(text);
        }
        return 0;
    }

    // ── shared utilities ────────────────────────────────────────────────

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    protected boolean isPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (NoSuchElementException ex) {
            return false;
        }
    }

    protected void waitForPreloader() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.invisibilityOfElementLocated(PRELOADER));
        } catch (TimeoutException ignored) {
            // If it never clears, downstream assertions will surface the real problem.
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }
}
