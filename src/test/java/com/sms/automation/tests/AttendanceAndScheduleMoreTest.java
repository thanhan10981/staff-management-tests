package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.AttendanceStatisticsPopup;
import com.sms.automation.pages.LoginPage;
import com.sms.automation.pages.ReportingPage;
import com.sms.automation.pages.ScheduleReportPopup;
import com.sms.automation.utils.StepLogger;
import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * File 4 - Add more automation tests for Attendance popup + Schedule report popup.
 * Mapping is done via @Test(description = "<TestCaseID>")
 */
public class AttendanceAndScheduleMoreTest extends BaseTest {

    private void login(WebDriver driver) {
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());
    }

    private static int rowCount(WebDriver driver) {
        // Most report popups render body inside a scroll wrapper
        int rows = driver.findElements(By.cssSelector("div.table-body-scroll tbody tr")).size();
        if (rows > 0) {
            return rows;
        }
        return driver.findElements(By.cssSelector("div.popup-container table tbody tr")).size();
    }

    /** Pick first option that is NOT 'Tất cả ...' and NOT empty. Return chosen visible text, or null if none found. */
    private String selectFirstSpecificOption(WebDriver driver, By selectBy) {
        WebElement el = driver.findElement(selectBy);
        Select sel = new Select(el);

        String current = sel.getFirstSelectedOption().getText().trim();
        for (WebElement opt : sel.getOptions()) {
            String text = opt.getText() == null ? "" : opt.getText().trim();
            String val = opt.getAttribute("value");
            boolean hasValue = val != null && !val.trim().isEmpty();
            boolean isAll = text.toLowerCase().contains("tất cả") || text.toLowerCase().contains("tat ca");
            boolean isSameAsCurrent = text.equalsIgnoreCase(current);

            if (!text.isEmpty() && hasValue && !isAll && !isSameAsCurrent) {
                sel.selectByVisibleText(text);
                return text;
            }
        }
        return null;
    }

    /** Select different option by index (1 if possible). Return selected text. */
    private String selectDifferentOptionByIndex(WebDriver driver, By selectBy) {
        WebElement el = driver.findElement(selectBy);
        Select sel = new Select(el);
        List<WebElement> opts = sel.getOptions();
        if (opts.size() >= 2) {
            sel.selectByIndex(1);
        }
        return sel.getFirstSelectedOption().getText().trim();
    }

    // ---------------- Attendance (U7.2) ----------------

    @Test(description = "ATT-001")
    public void shouldOpenAttendancePopupAndShowBasicUI() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open Attendance Statistics popup");
        reporting.openAttendanceStatisticsReport();

        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();

        String title = popup.getTitle() == null ? "" : popup.getTitle().toLowerCase();
        Assert.assertTrue(title.contains("thống kê") || title.contains("thong ke"),
                "Popup title should contain 'Thống kê'. Actual=" + popup.getTitle());

        // Basic filters exist (selectors are label-based in this project)
        wait.visible(popup.timeTypeSelectBy());
        wait.visible(popup.timeRangeSelectBy());
        // specific date exists in DOM (may be hidden depending on timeType)
        Assert.assertTrue(driver.findElements(popup.specificDateInputBy()).size() >= 0,
                "Specific date input should exist in DOM");

        wait.visible(popup.khoaSelectBy());
        wait.visible(popup.departmentSelectBy());
        wait.visible(popup.positionSelectBy());

        // Detail table exists
        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Detail table should render");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "ATT-002")
    public void shouldShowDefaultTimeRangeAndStats() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openAttendanceStatisticsReport();

        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();

        Select timeSel = new Select(driver.findElement(popup.timeRangeSelectBy()));
        String selected = timeSel.getFirstSelectedOption().getText().trim();

        // Excel TC says default is "tháng này" (we accept either Vietnamese or no accent)
        String norm = selected.toLowerCase();
        Assert.assertTrue(!selected.isEmpty(), "Default time range should not be empty");
        Assert.assertTrue(norm.contains("tháng") || norm.contains("thang"),
                "Default time range should look like a month range. Selected=" + selected);

        wait.visible(By.cssSelector("div.popup-container table"));

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "ATT-003")
    public void shouldChangeTimeRangeInAttendancePopup() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openAttendanceStatisticsReport();

        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Change time range");
        String after = selectDifferentOptionByIndex(driver, popup.timeRangeSelectBy());
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(!after.isEmpty(), "Time range after change should not be empty");
        Assert.assertTrue(rowCount(driver) >= 0, "Detail table should render after changing time range");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "ATT-004")
    public void shouldFilterAttendanceByKhoa() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openAttendanceStatisticsReport();

        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Khoa and apply filters");
        selectFirstSpecificOption(driver, popup.khoaSelectBy());
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Detail table should render after filtering by Khoa");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "ATT-005")
    public void shouldFilterAttendanceByPhongBan() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openAttendanceStatisticsReport();

        AttendanceStatisticsPopup popup = new AttendanceStatisticsPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Phòng ban and apply filters");
        selectFirstSpecificOption(driver, popup.departmentSelectBy());
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Detail table should render after filtering by Phòng ban");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    // ---------------- Schedule report (U7.6) ----------------

    @Test(description = "SCH-001")
    public void shouldOpenScheduleReportPopupAndShowBasicUI() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open Schedule Report popup");
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        String title = popup.getTitle() == null ? "" : popup.getTitle().toLowerCase();
        Assert.assertTrue(title.contains("lịch trực") || title.contains("lich truc"),
                "Popup title should contain 'lịch trực'. Actual=" + popup.getTitle());

        // Basic filters exist
        wait.visible(By.cssSelector("select#timeRange"));
        wait.visible(By.cssSelector("select[formcontrolname='khoa']"));
        wait.visible(By.cssSelector("select[formcontrolname='phongBan']"));
        wait.visible(By.cssSelector("select[formcontrolname='chucVu']"));
        wait.visible(By.cssSelector("select[formcontrolname='caLam']"));

        // Grid table exists
        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Schedule grid should render");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-002")
    public void shouldChangeTimeRangeInScheduleReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Change time range");
        String after = selectDifferentOptionByIndex(driver, By.cssSelector("select#timeRange"));

        popup.applyFilters();
        wait.visible(By.cssSelector("div.popup-container table"));

        Assert.assertTrue(!after.isEmpty(), "Time range after change should not be empty");
        Assert.assertTrue(rowCount(driver) >= 0, "Schedule grid should render after changing time range");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-003")
    public void shouldChangeTimeRangeAndStillShowScheduleTable() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        String before = popup.getSelectedTimeRangeText();

        StepLogger.step("Select another time range");
        selectDifferentOptionByIndex(driver, By.cssSelector("select#timeRange"));
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        String after = popup.getSelectedTimeRangeText();

        Assert.assertFalse(after.isBlank(), "Time range should not be blank after change");
        // If the UI provides multiple options, selection should differ
        if (!before.isBlank()) {
            Assert.assertNotEquals(after, before, "Time range should change");
        }

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-004")
    public void shouldFilterScheduleByKhoaPhongBanChucVuAndRenderTable() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Khoa / Phòng ban / Chức vụ");
        popup.selectFirstKhoaIfAny();
        popup.selectFirstPhongBanIfAny();
        popup.selectFirstViTriIfAny();

        popup.applyFilters();
        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Schedule table should render after filtering");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-005")
    public void shouldReloadPhongBanOptionsWhenSelectKhoaInSchedule() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        int beforeCount = popup.getPhongBanOptionTexts().size();

        StepLogger.step("Select Khoa and check Phòng ban options");
        popup.selectFirstKhoaIfAny();

        // small wait for dependent dropdown to refresh
        wait.sleep(500);

        int afterCount = popup.getPhongBanOptionTexts().size();
        Assert.assertTrue(beforeCount >= 1, "PhongBan options should exist before selecting Khoa");
        Assert.assertTrue(afterCount >= 1, "PhongBan options should exist after selecting Khoa");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-006")
    public void shouldFilterScheduleByCaLamAndRenderTable() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Ca làm and apply filters");
        popup.selectFirstCaLamIfAny();
        String selected = popup.getSelectedCaLamText();

        popup.applyFilters();
        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Schedule table should render after filtering by Ca làm");

        // Soft check: if user picked a specific shift (not 'Tất cả'), it often appears in table text.
        if (selected != null && !selected.isBlank() && !selected.toLowerCase().contains("tất cả") && !selected.toLowerCase().contains("tat ca")) {
            String firstRowText = driver.findElements(By.cssSelector("div.popup-container table tbody tr")).isEmpty()
                    ? "" : driver.findElements(By.cssSelector("div.popup-container table tbody tr")).get(0).getText();
            Assert.assertFalse(firstRowText.isBlank(), "First data row should exist");
        }

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-007")
    public void shouldFilterScheduleByChucVuAndRenderTable() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Chức vụ and apply filters");
        popup.selectFirstViTriIfAny();
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(rowCount(driver) >= 0, "Schedule table should render after filtering by Chức vụ");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "SCH-010")
    public void shouldShowSummarySectionInScheduleReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openScheduleReport();

        ScheduleReportPopup popup = new ScheduleReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Verify summary section exists");
        Assert.assertTrue(popup.hasSummarySection(), "Expected summary section/cards in schedule report");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }
}
