package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test
    public void TC_LOGIN_01_LoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("admin01", "123456");

        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"),
                "Không chuyển sang dashboard sau login");
    }
}
