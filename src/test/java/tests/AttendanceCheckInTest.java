package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceCheckInTest extends BaseTest {

    @Test
    public void TC_U3_1_02_01_CheckInSuccess() {
        // TC-U3.1-02-01: Chấm công vào thành công
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInButton();

        String checkInTime = attendance.getCheckInTime();
        Assert.assertFalse(checkInTime.equals("Chưa chấm vào"), "Giờ vào chưa được ghi nhận");
    }

    @Test
    public void TC_U3_1_02_02_VerifyToastMessage() {
        // TC-U3.1-02-02: Hiển thị thông báo giờ vào
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInButton();

        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Giờ vào đã được ghi nhận"), "Thông báo giờ vào chưa hiển thị");
    }

    @Test
    public void TC_U3_1_02_03_VerifyCheckInUpdated() {
        // TC-U3.1-02-03: Cập nhật giờ vào trên giao diện
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInButton();

        String checkInTime = attendance.getCheckInTime();
        Assert.assertFalse(checkInTime.equals("Chưa chấm vào"), "Giờ vào không được cập nhật trên giao diện");
    }

    @Test
    public void TC_U3_1_02_04_PreventDoubleCheckIn() {
        // TC-U3.1-02-04: Không cho chấm công vào lần 2
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInButton();

        boolean isDisabled = attendance.isCheckInButtonDisabled();
        Assert.assertTrue(isDisabled, "Nút chấm công vào không bị disable sau khi đã chấm công");
    }

    @Test
    public void TC_U3_1_02_05_ButtonDisabledWhileProcessing() {
        // TC-U3.1-02-05: Disable nút khi đang xử lý
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);
        attendance.clickCheckInButton();

        boolean isDisabled = attendance.isCheckInButtonDisabled();
        Assert.assertTrue(isDisabled, "Nút không bị disable khi đang xử lý");
    }
}
