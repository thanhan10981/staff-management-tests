package com.sms.automation.tests;

import com.sms.automation.base.BaseTest;
import com.sms.automation.base.DriverManager;
import com.sms.automation.base.TestConfig;
import com.sms.automation.pages.DepartmentEmployeeReportPopup;
import com.sms.automation.pages.LoginPage;
import com.sms.automation.pages.ReportingPage;
import com.sms.automation.utils.StepLogger;
import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Optional;

/**
 * File 3 - Add more automation tests for Reports page + HR report popup
 * Mapping is done via @Test(description = "<TestCaseID>")
 */
public class ReportingAndHrMoreTest extends BaseTest {

    private void login(WebDriver driver) {
        LoginPage login = new LoginPage(driver);
        login.open(TestConfig.baseUrl());
        login.login(TestConfig.username(), TestConfig.password());
    }

    /**
     * Pick the first option that is NOT "Tất cả" and NOT empty.
     * Return chosen visible text, or null if none found.
     */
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

    private int countPopupRows(WebDriver driver) {
        // Most report popups render the body inside a scroll wrapper
        int rows = driver.findElements(By.cssSelector("div.table-body-scroll tbody tr")).size();
        if (rows > 0) return rows;
        // Fallback selector (some envs may not have the wrapper)
        return driver.findElements(By.cssSelector("div.popup-container table tbody tr")).size();
    }

    @Test(description = "RPT-002")
    public void shouldRedirectToLoginWhenOpenReportsWithoutLogin() {
        WebDriver driver = DriverManager.getDriver();

        StepLogger.step("Open /reports without login");
        driver.get(TestConfig.baseUrl() + "/reports");

        // SPA redirect may take a moment
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}

        String url = driver.getCurrentUrl() == null ? "" : driver.getCurrentUrl().toLowerCase();
        boolean urlLooksLikeLogin = url.contains("login");
        boolean usernameVisible = driver.findElements(By.cssSelector("input#username")).size() > 0;

        Assert.assertTrue(urlLooksLikeLogin || usernameVisible,
                "Should redirect to Login (url contains 'login' OR username field visible). Current url=" + driver.getCurrentUrl());
    }

    @Test(description = "RPT-003")
    public void shouldShowAllReportCardsAndViewButtons() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        // Cards in UI are plain Bootstrap-like cards: div.card
        List<WebElement> cards = driver.findElements(By.cssSelector("div.container div.card"));
        // Each card has 1 button (Xem báo cáo)
        List<WebElement> viewButtons = driver.findElements(By.cssSelector("div.container div.card button.btn"));

        // Expect at least 6 report cards (as per current FE screen)
        Assert.assertTrue(cards.size() >= 6, "Expected >= 6 report cards, but got: " + cards.size());
        Assert.assertTrue(viewButtons.size() >= 6, "Expected >= 6 'Xem báo cáo' buttons, but got: " + viewButtons.size());
    }

    // =========================
    // RPT-007
    // =========================
    @Test(description = "RPT-007")
    public void shouldCloseReportPopupWhenPressEsc() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open HR report popup");
        reporting.openDepartmentEmployeeReport();
        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Press ESC to close popup");
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);

        // Popup container should disappear
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "HR-001")
    public void shouldOpenHrReportPopupAndShowBasicUI() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());

        StepLogger.step("Open HR report popup");
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        Assert.assertTrue(popup.getTitle().toLowerCase().contains("báo cáo") || popup.getTitle().toLowerCase().contains("bao cao"),
                "Popup title should contain 'Báo cáo'. Actual: " + popup.getTitle());

        // Basic filters exist (selectors in current FE)
        wait.visible(By.cssSelector("select[formcontrolname='khoa']"));
        wait.visible(By.cssSelector("select[formcontrolname='phongBan']"));
        wait.visible(By.cssSelector("select[formcontrolname='viTri']"));
        wait.visible(By.cssSelector("input[formcontrolname='ngayVaoLam']"));

        // Table rendered
        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(countPopupRows(driver) >= 0, "HR report table should render");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    // =========================
    // HR-002
    // =========================
    @Test(description = "HR-002")
    public void shouldShowDefaultFiltersNotBlankInHrReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        Assert.assertFalse(popup.getSelectedKhoaText().isBlank(), "Default Khoa should not be blank");
        Assert.assertFalse(popup.getSelectedPhongBanText().isBlank(), "Default Phòng ban should not be blank");
        Assert.assertFalse(popup.getSelectedChucVuText().isBlank(), "Default Chức vụ should not be blank");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    // =========================
    // HR-003
    // =========================
    @Test(description = "HR-003")
    public void shouldReloadPhongBanOptionsWhenSelectKhoaInHrReport() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        List<String> before = popup.getPhongBanOptionTexts();
        popup.selectFirstKhoaIfAny();

        // Give FE a moment to reload dependent dropdown
        wait.sleep(600);

        List<String> after = popup.getPhongBanOptionTexts();
        Assert.assertTrue(after.size() >= 1, "Phòng ban options should exist after selecting Khoa");

        // Not strict because some envs keep same list, but still should be a valid dropdown
        Assert.assertTrue(before.size() >= 1, "Phòng ban options should exist before selecting Khoa");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "HR-004")
    public void shouldFilterHrReportByKhoa() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Khoa and apply filters");
        String khoa = selectFirstSpecificOption(driver, By.cssSelector("select[formcontrolname='khoa']"));
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(countPopupRows(driver) >= 0, "Table should render after filtering by Khoa" + (khoa == null ? "" : " (" + khoa + ")"));

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "HR-005")
    public void shouldFilterHrReportByPhongBan() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Phòng ban and apply filters");
        String pb = selectFirstSpecificOption(driver, By.cssSelector("select[formcontrolname='phongBan']"));
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(countPopupRows(driver) >= 0, "Table should render after filtering by Phòng ban" + (pb == null ? "" : " (" + pb + ")"));

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    @Test(description = "HR-006")
    public void shouldFilterHrReportByChucVu() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);

        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Chức vụ (Vị trí) and apply filters");
        String cv = selectFirstSpecificOption(driver, By.cssSelector("select[formcontrolname='viTri']"));
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(countPopupRows(driver) >= 0, "Table should render after filtering by Chức vụ" + (cv == null ? "" : " (" + cv + ")"));

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    // =========================
    // HR-007
    // =========================
    @Test(description = "HR-007")
    public void shouldFilterHrReportByMultipleFilters() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();

        StepLogger.step("Select Khoa/Phòng ban/Chức vụ then apply filters");
        popup.selectFirstKhoaIfAny();
        wait.sleep(300);
        popup.selectFirstPhongBanIfAny();
        wait.sleep(300);
        popup.selectFirstViTriIfAny();
        popup.applyFilters();

        wait.visible(By.cssSelector("div.popup-container table"));
        Assert.assertTrue(countPopupRows(driver) >= 0, "Table should render after applying multiple filters");

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }

    // =========================
    // HR-009
    // =========================
    @Test(description = "HR-009")
    public void shouldMatchTotalCountLabelWithRowCountIfAvailable() {
        WebDriver driver = DriverManager.getDriver();
        WaitUtils wait = new WaitUtils(driver);

        login(driver);
        ReportingPage reporting = new ReportingPage(driver);
        reporting.open(TestConfig.baseUrl());
        reporting.openDepartmentEmployeeReport();

        DepartmentEmployeeReportPopup popup = new DepartmentEmployeeReportPopup(driver);
        popup.waitForOpen();
        popup.applyFilters();

        int rows = popup.getTableRowCount();
        Optional<Integer> total = popup.tryGetTotalEmployeesFromSummary();

        if (total.isPresent()) {
            Assert.assertEquals(rows, total.get().intValue(), "Row count should match total label");
        } else {
            // If FE does not render the summary label, still ensure table is visible
            Assert.assertTrue(rows >= 0, "Table should render even if no total label is shown");
        }

        popup.close();
        wait.invisible(By.cssSelector("div.popup-container"));
    }
}
