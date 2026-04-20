package com.periplus.qa.pages;

public class HomePage extends BasePage {

    public HomePage open() {
        driver.get(config.baseUrl());
        // Re-enter construction so the preloader wait runs against the freshly
        // navigated page, not the blank browser context we started from.
        return new HomePage();
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().startsWith(config.baseUrl());
    }
}
