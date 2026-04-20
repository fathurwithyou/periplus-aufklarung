package com.periplus.qa.base;

import com.periplus.qa.config.ConfigReader;
import com.periplus.qa.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Shared bootstrap for all test classes. One browser per test method keeps
 * state isolated; DriverManager backs it with a ThreadLocal so parallel
 * execution works when the suite opts in.
 */
public abstract class BaseTest {

    protected ConfigReader config;

    @BeforeMethod(alwaysRun = true)
    public void startDriver() {
        config = ConfigReader.get();
        DriverManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void stopDriver() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }
}
