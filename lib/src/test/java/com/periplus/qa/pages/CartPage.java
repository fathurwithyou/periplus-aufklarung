package com.periplus.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Locale;

public class CartPage extends BasePage {

    private static final By CONTENT = By.id("content");
    // Structured link to a product detail page — Periplus renders these as
    // <a href="/p/<isbn>/<slug>"> both in the cart table and the mini-cart.
    private static final By PRODUCT_LINK = By.cssSelector("#content a[href*='/p/']");
    private static final By EMPTY_PHRASE = By.xpath(
            "//*[@id='content']//*[contains("
                    + "translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),"
                    + "'shopping cart is empty')]");

    public boolean isLoaded() {
        waitVisible(CONTENT);
        String url = currentUrl();
        return url.contains("/cart");
    }

    public int itemCount() {
        return driver.findElements(PRODUCT_LINK).size();
    }

    public boolean isEmpty() {
        return itemCount() == 0 && isPresent(EMPTY_PHRASE);
    }

    public List<String> productTitles() {
        return driver.findElements(PRODUCT_LINK).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public boolean containsProduct(String expectedTitle) {
        String needle = expectedTitle.toLowerCase(Locale.ROOT);
        if (productTitles().stream()
                .map(t -> t.toLowerCase(Locale.ROOT))
                .anyMatch(t -> t.contains(needle))) {
            return true;
        }
        // Fallback: Periplus occasionally renders the title in an adjacent cell
        // rather than inside the product link. Scan the whole content block.
        List<WebElement> content = driver.findElements(CONTENT);
        return !content.isEmpty()
                && content.get(0).getText().toLowerCase(Locale.ROOT).contains(needle);
    }
}
