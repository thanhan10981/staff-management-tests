package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.DepartmentEmployeeReportPopup;
import com.sms.automation.pages.LoginPage;
import com.sms.automation.pages.ReportingPage;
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

public class DepartmentEmployeeReportTest extends BaseTest {

    @Test(description="HR-010")
    public void shouldExportExcelFromDepartmentEmployeeReport() throws Exception {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        // Clean downloads
        DownloadUtils.clearDirectory(TestConfig.downloadDir());

        // Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        // Go to reports
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        // Open popup
        StepLogger.step("Open Department Employee Report popup");
        reporting.openDepartmentEmployeeReport();
        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        // Filter (optional) - pick first available to make sure dropdown logic works
        popup.selectFirstKhoaIfAny();
        popup.selectFirstPhongBanIfAny();
        popup.selectFirstViTriIfAny();
        StepLogger.step("Apply filters");
        popup.applyFilters();

        // Export
        StepLogger.step("Click Export Excel");
        popup.exportExcel();

        // Wait for downloaded file (filename can vary by environment)
        Path downloaded = DownloadUtils.waitForAnyByExtension(TestConfig.downloadDir(), Duration.ofSeconds(60), "xlsx", "xls");

        Assert.assertTrue(downloaded.toFile().exists(), "Downloaded file should exist");
        Assert.assertTrue(downloaded.toFile().length() > 0, "Downloaded file should not be empty");

        // Close popup
        popup.close();
        wait.sleep(400);
    }

    @Test(description="HR-011")
    public void shouldOpenPrintWindowWhenExportPdfFromDepartmentEmployeeReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        // Login
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open Department Employee Report popup");
        reporting.openDepartmentEmployeeReport();
        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        String mainWindow = driver.getWindowHandle();

        popup.printPdf();

        // Wait for new window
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

        // Switch to the new window and validate content
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(mainWindow)) {
                driver.switchTo().window(h);
                break;
            }
        }

        // Some implementations render a print-friendly page without the exact title text.
        // We validate the page is not blank and looks like a report.
        String url = driver.getCurrentUrl() == null ? "" : driver.getCurrentUrl().toLowerCase();
        String source = driver.getPageSource();
        String norm = TextUtils.normalize(source);

        // Some browsers open Chrome's internal print preview (chrome://print) which is not our DOM.
        // In that case, simply treat the action as success.
        boolean openedPrintPreview = url.startsWith("chrome://") && url.contains("print");
        boolean looksLikeReport = openedPrintPreview
                || url.contains("print") || url.contains("pdf")
                || norm.contains("bao cao") || norm.contains("nhan su") || norm.contains("hrm");

        Assert.assertTrue(looksLikeReport, "PDF/print action should open a report or print preview");

        driver.close();
        driver.switchTo().window(mainWindow);

        popup.close();
        wait.sleep(300);
    }
}
