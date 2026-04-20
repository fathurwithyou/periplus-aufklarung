package com.periplus.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class SearchResultsPage extends BasePage {

    private static final By RESULT_CARDS =
            By.cssSelector(".single-product, .product-item, .product, [data-product-id]");
    private static final By RESULT_LINKS =
            By.cssSelector(".single-product a, .product-item a, .product a.product-title, a.product-link");

    public boolean hasResults() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_CARDS),
                ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("body"))));
        return !driver.findElements(RESULT_CARDS).isEmpty();
    }

    public int resultCount() {
        return driver.findElements(RESULT_CARDS).size();
    }

    public ProductDetailPage openFirstResult() {
        List<WebElement> cards = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(RESULT_CARDS));
        if (cards.isEmpty()) {
            throw new AssertionError("Search returned no results.");
        }
        WebElement firstLink = cards.get(0).findElements(By.tagName("a")).stream()
                .filter(a -> a.getDomAttribute("href") != null && !a.getDomAttribute("href").isBlank())
                .findFirst()
                .orElseGet(() -> driver.findElements(RESULT_LINKS).get(0));
        scrollIntoView(firstLink);
        waitForPreloader();
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstLink)).click();
        } catch (ElementClickInterceptedException retry) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstLink);
        }
        return new ProductDetailPage();
    }
}
