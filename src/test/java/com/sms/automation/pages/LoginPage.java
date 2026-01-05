package com.sms.automation.pages;

import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By usernameInput = By.cssSelector("input[formcontrolname='username']");
    private final By passwordInput = By.cssSelector("input[formcontrolname='password']");
    private final By loginButton = By.cssSelector("button.login-btn");
    private final By sidebar = By.cssSelector("aside.sidebar");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        wait.visible(usernameInput);
    }

    public void login(String username, String password) {
        wait.type(usernameInput, username);
        wait.type(passwordInput, password);
        wait.click(loginButton);

        // Wait until user is inside Layout (sidebar exists)
        wait.visible(sidebar);
    }
}
