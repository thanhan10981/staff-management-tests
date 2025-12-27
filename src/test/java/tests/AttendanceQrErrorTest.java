package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceQrErrorTest extends BaseTest {

    @Test
    public void TC_U3_2_03_01_QrExpired() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();
        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập quét QR hết hạn (FE: disable button hoặc set expired token)
        attendance.clickCheckInButton();

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("QR hết hạn") || toast.contains("QR expired"),
                "Không hiển thị cảnh báo QR hết hạn");
    }

    @Test
    public void TC_U3_2_03_02_InvalidQr() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();
        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập quét QR sai định dạng
        attendance.clickCheckInButton(); // FE: dùng mock token invalid

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("QR không hợp lệ") || toast.contains("Invalid QR"),
                "Không hiển thị cảnh báo QR không hợp lệ");
    }

    @Test
    public void TC_U3_2_03_03_NetworkError() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();
        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập mất kết nối mạng (FE có thể throw error khi gọi API)
        attendance.clickCheckInButton();

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Mất kết nối") || toast.contains("Network error"),
                "Không hiển thị cảnh báo mất mạng");
    }

    @Test
    public void TC_U3_2_03_04_SyncAfterNetwork() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();
        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập có mạng lại → đồng bộ dữ liệu
        attendance.clickCheckInButton();

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Đồng bộ thành công") || toast.contains("Sync successful"),
                "Không đồng bộ lại dữ liệu sau khi có mạng");
    }
}
