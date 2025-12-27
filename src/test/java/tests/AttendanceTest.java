package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceTest extends BaseTest {

    @Test
    public void TC_ATT_01_CheckIn_Success() {

        // 1. Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("admin01", "123456");

        // 2. Click tab Chấm công
        HeaderComponent header = new HeaderComponent(driver);
        header.goToAttendance();

        // 3. Chấm công vào
        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInOut();

        // 4. Verify giờ vào
        String checkInTime = attendance.getCheckInTime();
        Assert.assertFalse(checkInTime.equals("Chưa chấm vào"),
                "Giờ vào chưa được ghi nhận");
    }

    @Test
    public void TC_ATT_02_Open_QR_Popup() {

        // Login
        new LoginPage(driver).login("admin01", "123456");

        // Go Attendance
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.openQrPopup();

        Assert.assertTrue(attendance.isQrPopupDisplayed(),
                "Popup QR không hiển thị");
    }

    @Test
    public void TC_U3_1_01_01_Display_Employee_Info() {

        // Login
        new LoginPage(driver).login("admin01", "123456");

        // Go to Attendance
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        Assert.assertFalse(attendance.getEmployeeName().isEmpty(),
                "Tên nhân viên không hiển thị");

        Assert.assertFalse(attendance.getEmployeeRole().isEmpty(),
                "Chức vụ không hiển thị");
    }

    @Test
    public void TC_U3_1_01_02_Display_System_Clock_Realtime() throws InterruptedException {

        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        String time1 = attendance.getSystemClock();
        Thread.sleep(1500);
        String time2 = attendance.getSystemClock();

        Assert.assertNotEquals(time1, time2,
                "Đồng hồ hệ thống không cập nhật real-time");

        Assert.assertTrue(time1.matches("\\d{2}:\\d{2}:\\d{2}"),
                "Định dạng giờ không đúng hh:mm:ss");
    }
    @Test
    public void TC_U3_1_01_03_Display_Current_Shift() {

        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        Assert.assertEquals(attendance.getShiftName(), "Ca sáng",
                "Tên ca làm việc không đúng");

        Assert.assertEquals(attendance.getShiftTimeRange(), "07:00 - 15:00",
                "Thời gian ca làm việc không đúng");
    }
    @Test
    public void TC_U3_1_01_04_Default_Attendance_Status() {

        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        Assert.assertEquals(attendance.getCheckInTime(),
                "Chưa chấm vào",
                "Giờ vào không hiển thị mặc định");

        Assert.assertEquals(attendance.getCheckOutTime(),
                "Chưa chấm ra",
                "Giờ ra không hiển thị mặc định");
    }


}
