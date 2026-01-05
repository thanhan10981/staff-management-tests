package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.AttendanceStatisticsPopup;
import com.sms.automation.pages.LoginPage;
import com.sms.automation.pages.ReportingPage;
import com.sms.automation.utils.WaitUtils;
import com.sms.automation.utils.StepLogger;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class AttendanceStatisticsTest extends BaseTest {

    @Test(description="ATT-006")
    public void shouldShowStatsAndDetailTableWhenPickSpecificDate() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        // Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        // Open reports
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        // Open attendance popup
        StepLogger.step("Open Attendance Statistics popup");
        reporting.openAttendanceStatisticsReport();
        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();
        Assert.assertTrue(popup.getTitle().contains("Thống kê"), "Title should contain 'Thống kê'");

        // Wait stats + charts (basic render)
        popup.waitStatsVisible();
        popup.waitChartsVisible();

        // Set specific date to show detail table
        String today = LocalDate.now().toString(); // yyyy-MM-dd
        popup.setSpecificDate(today);
        popup.waitDetailTableVisible();

        // Close
        popup.close();
        wait.sleep(300);
    }
}
