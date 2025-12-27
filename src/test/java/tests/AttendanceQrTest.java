package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceQrTest extends BaseTest {

    @Test
    public void TC_U3_2_01_CreateQrToday() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        attendance.clickCreateQrButton();

        // TODO: nếu có toast/alert thông báo tạo QR thành công, verify ở đây
        // Assert.assertEquals(attendance.getToastMessage(), "Đã tạo mã QR hôm nay");
    }

    @Test
    public void TC_U3_2_02_ShowQrPopup() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        attendance.clickShowQrButton();
        Assert.assertTrue(attendance.isQrPopupDisplayed(), "Popup QR không hiển thị");
    }

    @Test
    public void TC_U3_2_03_VerifyEmployeeInfoOnQr() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        attendance.clickShowQrButton();

        Assert.assertEquals(attendance.getQrEmployeeName(), "Admin01");
        Assert.assertEquals(attendance.getQrEmployeeRole(), "Quản lý");
        Assert.assertEquals(attendance.getQrEmployeeDepartment(), "Phòng HCNS");
    }

    @Test
    public void TC_U3_2_04_QrCountdownDisplayed() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickShowQrButton();

        String countdown = attendance.getQrCountdown();
        Assert.assertTrue(countdown.matches("\\d{2}:\\d{2}"),
                "Countdown QR không đúng định dạng mm:ss");
    }

    @Test
    public void TC_U3_2_05_QrPopupAutoClose() throws InterruptedException {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickShowQrButton();

        // chờ hết thời gian QR (ví dụ 5 phút)
        Thread.sleep(305_000); // 5 phút + 5s buffer
        Assert.assertFalse(attendance.isQrPopupDisplayed(), "Popup QR không tự đóng sau khi hết hạn");
    }
}
