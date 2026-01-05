package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import page.LoginPage;

public class LoginTest extends BaseTest {

    @Test
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("admin01", "123456");

        // ✅ check url đã thoát login
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"),
                "Login không thành công - vẫn ở trang /login");
    }
}
