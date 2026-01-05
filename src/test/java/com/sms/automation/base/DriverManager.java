package com.sms.automation.base;

import org.openqa.selenium.WebDriver;

/**
 * Simple ThreadLocal holder for WebDriver so utilities can access it.
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void unload() {
        DRIVER.remove();
    }
}
