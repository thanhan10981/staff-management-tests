package com.sms.automation.pages;

import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ReportingPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By pageTitle = By.cssSelector("h1.title");

    // Card buttons are identical text ('Xem báo cáo'), so we anchor by card title
    private final By departmentEmployeeReportBtn = By.xpath("//div[contains(@class,'card')][.//h3[contains(normalize-space(),'Báo cáo nhân sự')]]//button[contains(@class,'btn')]");
    private final By attendanceStatisticsBtn = By.xpath("//div[contains(@class,'card')][.//h3[contains(normalize-space(),'Thống kê chấm công')]]//button[contains(@class,'btn')]");
    private final By scheduleReportBtn = By.xpath("//div[contains(@class,'card')][.//h3[contains(normalize-space(),'Báo cáo lịch trực')]]//button[contains(@class,'btn')]");

    public ReportingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/reports");
        wait.visible(pageTitle);
    }

    public String getTitle() {
        return wait.visible(pageTitle).getText();
    }

    public void openDepartmentEmployeeReport() {
        wait.click(departmentEmployeeReportBtn);
    }

    public void openAttendanceStatisticsReport() {
        wait.click(attendanceStatisticsBtn);
    }

    public void openScheduleReport() {
        wait.click(scheduleReportBtn);
    }
}
