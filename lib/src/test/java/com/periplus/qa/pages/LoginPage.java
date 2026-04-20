package com.periplus.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    private static final By EMAIL =
            By.cssSelector("input[name='email'], input#email, input[type='email']");
    private static final By PASSWORD =
            By.cssSelector("input[name='password'], input#password, input[type='password']");
    private static final By SUBMIT =
            By.cssSelector("button[type='submit'], input[type='submit'], button.btn-login");
    private static final By ERROR_BANNER =
            By.cssSelector(".alert-danger, .error, .flash-error");

    public HomePage loginAs(String email, String password) {
        WebElement emailField = waitVisible(EMAIL);
        emailField.clear();
        emailField.sendKeys(email);

        WebElement passwordField = waitVisible(PASSWORD);
        passwordField.clear();
        passwordField.sendKeys(password);

        waitClickable(SUBMIT).click();

        // Heuristic: login succeeded when we're no longer on the /account/Login URL.
        wait.until(ExpectedConditions.not(ExpectedConditions.urlMatches("(?i).*/account/login.*")));
        return new HomePage();
    }

    public boolean hasError() {
        return isPresent(ERROR_BANNER);
    }

    public String errorMessage() {
        return isPresent(ERROR_BANNER) ? driver.findElement(ERROR_BANNER).getText() : "";
    }
}
