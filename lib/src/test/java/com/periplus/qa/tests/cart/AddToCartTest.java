package com.periplus.qa.tests.cart;

import com.periplus.qa.base.BaseTest;
import com.periplus.qa.pages.CartPage;
import com.periplus.qa.pages.HomePage;
import com.periplus.qa.pages.ProductDetailPage;
import com.periplus.qa.pages.SearchResultsPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Covers TC_CART_001 — "Add a single product to cart from PDP (authenticated)".
 *
 * Scenario:
 *   1. Open Chrome on https://www.periplus.com/
 *   2. Log in with a registered account
 *   3. Search for a product
 *   4. Open the first result
 *   5. Click Add to Cart
 *   6. Verify the product appears in the cart
 */
public class AddToCartTest extends BaseTest {

    @Test(groups = {"smoke", "cart"},
            description = "Logged-in user can add a product to the shopping cart.")
    public void shouldAddProductToCartAfterLogin() {
        HomePage home = new HomePage().open();
        assertTrue(home.isLoaded(), "Home page did not load at baseUrl.");

        home.openLogin().loginAs(config.email(), config.password());

        SearchResultsPage results = home.search(config.searchKeyword());
        assertTrue(results.hasResults(),
                "Search for '" + config.searchKeyword() + "' returned no results.");

        ProductDetailPage pdp = results.openFirstResult();
        String productTitle = pdp.productTitle();
        assertNotNull(productTitle, "Product title could not be read on PDP.");
        assertFalse(productTitle.isBlank(), "Product title on PDP is blank.");

        pdp.addToCart();

        CartPage cart = pdp.openCart();
        assertTrue(cart.isLoaded(), "Cart page did not load.");
        assertFalse(cart.isEmpty(),
                "Cart is empty after clicking Add to Cart (expected the product to be present).");
        assertTrue(cart.containsProduct(productTitle),
                "Cart does not contain the added product. "
                        + "Expected title to match: '" + productTitle + "'. "
                        + "Actual items: " + cart.productTitles());
    }
}
