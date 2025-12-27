package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

public class AttendanceCheckOutTest extends BaseTest {

    @Test
    public void TC_U3_1_03_01_CheckOut_Success() {
        // 1. Login
        new LoginPage(driver).login("admin01", "123456");

        // 2. Vào tab Chấm công
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // 3. Chấm công vào trước
        if(attendance.getCheckInTime().equals("Chưa chấm vào")) {
            attendance.clickCheckInButton();
        }

        // 4. Chấm công ra
        attendance.clickCheckOutButton();

        // 5. Verify giờ ra được ghi nhận
        String checkOutTime = attendance.getCheckOutTime();
        Assert.assertFalse(checkOutTime.equals("Chưa chấm ra"), "Giờ ra chưa được ghi nhận");
    }

    @Test
    public void TC_U3_1_03_02_ShowCheckOutToast() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        if(attendance.getCheckInTime().equals("Chưa chấm vào")) {
            attendance.clickCheckInButton();
        }

        attendance.clickCheckOutButton();

        // Verify thông báo giờ ra
        String toast = attendance.getToastMessage();
        Assert.assertTrue(toast.contains("Giờ ra đã được ghi nhận"),
                "Thông báo giờ ra chưa hiển thị");
    }

    @Test
    public void TC_U3_1_03_03_CheckOutTimeUpdated() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        if(attendance.getCheckInTime().equals("Chưa chấm vào")) {
            attendance.clickCheckInButton();
        }

        attendance.clickCheckOutButton();

        String checkOutTime = attendance.getCheckOutTime();
        Assert.assertFalse(checkOutTime.equals("Chưa chấm ra"),
                "Giờ ra trên giao diện chưa cập nhật đúng");
    }

    @Test
    public void TC_U3_1_03_04_DisallowCheckOutWithoutCheckIn() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Nếu chưa checkin, bấm checkout
        if(attendance.getCheckInTime().equals("Chưa chấm vào")) {
            attendance.clickCheckOutButton();

            // Kiểm tra toast cảnh báo
            String toast = attendance.getToastMessage();
            Assert.assertTrue(toast.contains("Chưa chấm vào"),
                    "Hệ thống không cảnh báo khi chưa checkin mà bấm checkout");
        }
    }

    @Test
    public void TC_U3_1_03_05_ButtonDisabledAfterCheckOut() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Check-in + Check-out
        if(attendance.getCheckInTime().equals("Chưa chấm vào")) {
            attendance.clickCheckInButton();
        }
        if(attendance.getCheckOutTime().equals("Chưa chấm ra")) {
            attendance.clickCheckOutButton();
        }

        // Verify nút hiển thị "Đã hoàn tất" và disable
        Assert.assertTrue(attendance.isCheckInButtonDisabled(), "Nút chưa bị disable sau khi hoàn tất");
        Assert.assertEquals(attendance.getCheckInButtonText(), "Đã hoàn tất");
    }
}
