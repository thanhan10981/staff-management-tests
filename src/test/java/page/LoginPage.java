package page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By username = By.cssSelector("input[formcontrolname='username']");
    private final By password = By.cssSelector("input[formcontrolname='password']");

    // ✅ XPath nút đăng nhập đúng bạn đưa
    private final By loginBtn = By.xpath("//button[@class='mdc-button mat-mdc-button-base full login-btn mdc-button--raised mat-mdc-raised-button mat-primary']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public void open() {
        driver.get("http://localhost:4200/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(username));
    }

    public void login(String user, String pass) {
        wait.until(ExpectedConditions.elementToBeClickable(username)).clear();
        driver.findElement(username).sendKeys(user);

        wait.until(ExpectedConditions.elementToBeClickable(password)).clear();
        driver.findElement(password).sendKeys(pass);

        wait.until(ExpectedConditions.elementToBeClickable(loginBtn)).click();

        // ✅ chờ vào dashboard sau login
        wait.until(ExpectedConditions.urlContains("/dashboard"));
    }
}
