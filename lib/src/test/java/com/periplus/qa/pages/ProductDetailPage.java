package com.periplus.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

public class ProductDetailPage extends BasePage {

    private static final By PRODUCT_TITLE_H2 =
            By.cssSelector(".product-info h2, .product-details h2, h2");
    private static final By ADD_TO_CART_BUTTON =
            By.cssSelector("button.btn-add-to-cart, button#button-cart, button[onclick*='willAddtoCart']");

    /**
     * The Periplus PDP renders the book name inside an unclassed {@code <h2>},
     * so the reliable identifier is the first segment of the page title:
     * {@code "Atomic Habits | James Clear | 9781847941831 | Periplus ..."}.
     */
    public String productTitle() {
        String pageTitle = driver.getTitle();
        if (pageTitle != null && pageTitle.contains("|")) {
            return pageTitle.substring(0, pageTitle.indexOf('|')).trim();
        }
        WebElement heading = waitVisible(PRODUCT_TITLE_H2);
        return heading.getText().trim();
    }

    public ProductDetailPage addToCart() {
        waitForPreloader();
        WebElement button = waitClickable(ADD_TO_CART_BUTTON);
        scrollIntoView(button);
        try {
            button.click();
        } catch (ElementClickInterceptedException retry) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }
        // Periplus routes add-to-cart through a JS handler (willAddtoCart) that
        // updates the header cart badge asynchronously. Give it a chance to tick
        // over before we navigate to the cart URL so we don't race the POST.
        wait.until(drv -> cartBadgeCount() > 0
                || isPresent(By.cssSelector(".swal2-popup, .alert-success, #notification-box-top .success")));
        return this;
    }
}
