package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceHistoryTest extends BaseTest {

    @Test
    public void TC_U3_1_04_01_SaveAttendanceData() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        Assert.assertTrue(attendance.getHistoryRows().size() > 0,
                "Không có dữ liệu chấm công nào trong lịch sử");
    }

    @Test
    public void TC_U3_1_04_02_DisplayHistoryTable() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        // Kiểm tra các cột đầu tiên có dữ liệu
        Assert.assertFalse(attendance.getHistoryDate(0).isEmpty(), "Cột Ngày trống");
        Assert.assertFalse(attendance.getHistoryShift(0).isEmpty(), "Cột Ca trống");
    }

    @Test
    public void TC_U3_1_04_03_DisplayCorrectStatus() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        String status = attendance.getHistoryStatus(0);
        Assert.assertTrue(status.equals("Có mặt") || status.equals("Đi muộn") ||
                status.equals("Vắng") || status.equals("Nghỉ"), "Trạng thái không hợp lệ");
    }

    @Test
    public void TC_U3_1_04_04_CheckWorkHourFormat() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        String workHour = attendance.getHistoryWorkHour(0);
        Assert.assertTrue(workHour.matches("\\d+h \\d+m"), "Định dạng giờ làm không đúng: " + workHour);
    }
}
