package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HeaderComponent {

    WebDriver driver;

    By attendanceTab = By.cssSelector("a[routerlink='/attendance']");

    public HeaderComponent(WebDriver driver) {
        this.driver = driver;
    }

    public void goToAttendance() {
        driver.findElement(attendanceTab).click();
    }
}
