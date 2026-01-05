package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.LoginPage;
import com.sms.automation.pages.ReportingPage;
import com.sms.automation.pages.ScheduleReportPopup;
import com.sms.automation.utils.DownloadUtils;
import com.sms.automation.utils.TextUtils;
import com.sms.automation.utils.WaitUtils;
import com.sms.automation.utils.StepLogger;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;

public class ScheduleReportTest extends BaseTest {

    @Test(description="SCH-011")
    public void shouldExportExcelFromScheduleReport() throws Exception {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        DownloadUtils.clearDirectory(TestConfig.downloadDir());

        // Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        // Reports
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open Schedule Report popup");
        reporting.openScheduleReport();
        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        // Select some filters (optional)
        popup.selectTimeByValue("THIS_WEEK");
        popup.selectFirstKhoaIfAny();
        StepLogger.step("Apply filters");
        popup.applyFilters();

        // Export Excel
        StepLogger.step("Click Export Excel");
        popup.exportExcel();

        // Wait for downloaded file (filename may be dynamic)
        Path downloaded = DownloadUtils.waitForAnyByExtension(TestConfig.downloadDir(), Duration.ofSeconds(60), "xlsx", "xls");

        Assert.assertTrue(downloaded.toFile().exists(), "Downloaded file should exist");
        Assert.assertTrue(downloaded.toFile().length() > 0, "Downloaded file should not be empty");

        popup.close();
        wait.sleep(300);
    }

    @Test(description="SCH-012")
    public void shouldOpenPrintWindowWhenExportPdfFromScheduleReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        // Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        // Reports
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open Schedule Report popup");
        reporting.openScheduleReport();
        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        String mainWindow = driver.getWindowHandle();
        popup.printPdf();

        // Wait new window
        boolean opened = false;
        for (int i = 0; i < 30; i++) {
            Set<String> handles = driver.getWindowHandles();
            if (handles.size() > 1) {
                opened = true;
                break;
            }
            wait.sleep(300);
        }

        Assert.assertTrue(opened, "PDF print window should open");

        for (String h : driver.getWindowHandles()) {
            if (!h.equals(mainWindow)) {
                driver.switchTo().window(h);
                break;
            }
        }

        String url = driver.getCurrentUrl() == null ? "" : driver.getCurrentUrl().toLowerCase();
        String source = driver.getPageSource();
        String norm = TextUtils.normalize(source);

        boolean openedPrintPreview = url.startsWith("chrome://") && url.contains("print");
        boolean looksLikeReport = openedPrintPreview
                || url.contains("print") || url.contains("pdf")
                || norm.contains("bao cao") || norm.contains("lich truc") || norm.contains("hrm");

        Assert.assertTrue(looksLikeReport, "PDF/print action should open a report or print preview");

        driver.close();
        driver.switchTo().window(mainWindow);

        popup.close();
        wait.sleep(300);
    }
}
