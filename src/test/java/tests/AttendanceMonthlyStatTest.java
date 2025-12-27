package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.HeaderComponent;
import pages.LoginPage;

import java.time.LocalDate;

public class AttendanceMonthlyStatTest extends BaseTest {

    @Test
    public void TC_U3_1_05_01_DefaultMonthStat() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue(); // 1..12
        int currentYear = now.getYear();

        Assert.assertEquals(attendance.getSelectedMonth(), currentMonth,
                "Tháng mặc định không đúng");
        Assert.assertEquals(attendance.getSelectedYear(), currentYear,
                "Năm mặc định không đúng");
    }

    @Test
    public void TC_U3_1_05_02_ChangeMonthStat() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        // Chọn tháng 1 (Tháng 1)
        attendance.selectMonth(1);

        Assert.assertEquals(attendance.getSelectedMonth(), 1,
                "Tháng thay đổi không hiển thị đúng");
    }

    @Test
    public void TC_U3_1_05_03_ChangeYearStat() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        attendance.selectYear(2025);

        Assert.assertEquals(attendance.getSelectedYear(), 2025,
                "Năm thay đổi không hiển thị đúng");
    }

    @Test
    public void TC_U3_1_05_04_TotalDaysAndHours() {
        new LoginPage(driver).login("admin01", "123456");
        new HeaderComponent(driver).goToAttendance();

        AttendancePage attendance = new AttendancePage(driver);

        String totalDays = attendance.getTotalWorkDays();
        String totalHours = attendance.getTotalWorkHours();

        Assert.assertFalse(totalDays.isEmpty(), "Tổng số ngày làm trống");
        Assert.assertFalse(totalHours.isEmpty(), "Tổng giờ làm trống");

        // Nếu muốn parse thành số và kiểm tra >=0
        int days = Integer.parseInt(totalDays);
        double hours = Double.parseDouble(totalHours);

        Assert.assertTrue(days >= 0, "Tổng số ngày âm");
        Assert.assertTrue(hours >= 0, "Tổng số giờ âm");
    }
}
