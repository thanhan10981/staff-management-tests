package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.*;
import com.sms.automation.utils.WaitUtils;
import com.sms.automation.utils.StepLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ReportingSmokeTest extends BaseTest {

    @Test(description="RPT-001;RPT-004;RPT-005;RPT-006")
    public void shouldOpenReportingPageAndOpenCloseRequiredPopups() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        // 1) Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        // 2) Open Reporting page
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        Assert.assertTrue(reporting.getTitle().contains("Báo cáo"), "Reporting page title should contain 'Báo cáo'");

        // 3) Open/close: HR report
        StepLogger.step("Open Department Employee Report popup");
        reporting.openDepartmentEmployeeReport();
        DepartmentEmployeeReportPopup dep = new DepartmentEmployeeReportPopup(driver);
        dep.waitForOpen();
        Assert.assertTrue(dep.getTitle().contains("Báo cáo"), "Popup title should contain 'Báo cáo'");
        dep.close();
        wait.invisible(By.cssSelector("h2.popup-title"));

        // 4) Open/close: Attendance statistics
        StepLogger.step("Open Attendance Statistics popup");
        reporting.openAttendanceStatisticsReport();
        AttendanceStatisticsPopup att = new AttendanceStatisticsPopup(driver);
        att.waitForOpen();
        Assert.assertTrue(att.getTitle().contains("Thống kê"), "Popup title should contain 'Thống kê'");
        att.close();
        wait.invisible(By.cssSelector("h1.page-title"));

        // 5) Open/close: Schedule report
        StepLogger.step("Open Schedule Report popup");
        reporting.openScheduleReport();
        ScheduleReportPopup sch = new ScheduleReportPopup(driver);
        sch.waitForOpen();
        Assert.assertTrue(sch.getTitle().contains("Báo cáo lịch trực"), "Popup title should be schedule report");
        sch.close();
        wait.invisible(By.cssSelector("h2.popup-title"));
    }
}
