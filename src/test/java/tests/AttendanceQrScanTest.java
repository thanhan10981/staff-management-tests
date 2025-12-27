package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceQrScanTest extends BaseTest {

    @Test
    public void TC_U3_2_02_01_CheckInViaQr() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập quét QR bằng click button checkin
        attendance.clickCheckInButton();

        String checkInTime = attendance.getCheckInTime();
        Assert.assertFalse(checkInTime.isEmpty(), "Giờ vào chưa được ghi nhận");

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Chấm công thành công"), "Toast không hiển thị chấm công thành công");
    }

    @Test
    public void TC_U3_2_02_02_CheckOutViaQr() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Giả lập quét QR lần 2 = chấm ra
        attendance.clickCheckInButton(); // click lần 2

        String checkOutTime = attendance.getCheckOutTime();
        Assert.assertFalse(checkOutTime.isEmpty(), "Giờ ra chưa được ghi nhận");

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Chấm công thành công"), "Toast không hiển thị chấm công thành công");
    }

    @Test
    public void TC_U3_2_02_04_SyncHistoryAndStats() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Sau khi chấm công, kiểm tra dữ liệu lịch sử và thống kê tháng
        String checkInTime = attendance.getCheckInTime();
        String checkOutTime = attendance.getCheckOutTime();

        Assert.assertFalse(checkInTime.isEmpty(), "Giờ vào chưa sync lịch sử");
        Assert.assertFalse(checkOutTime.isEmpty(), "Giờ ra chưa sync lịch sử");

        // TODO: nếu muốn, có thể get thống kê tháng
        // String totalDays = attendance.getTotalWorkDays();
        // Assert.assertTrue(Integer.parseInt(totalDays) > 0, "Dữ liệu thống kê chưa sync");
    }
}
