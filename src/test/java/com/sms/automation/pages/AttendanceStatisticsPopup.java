package com.sms.automation.pages;

import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class AttendanceStatisticsPopup {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By title = By.cssSelector("h1.page-title");
    private final By closeBtn = By.cssSelector("button.close-btn");

    private final By timeRangeSelect = By.xpath("//label[normalize-space()='Thời gian']/following-sibling::select");
    private final By khoaSelect = By.xpath("//label[normalize-space()='Khoa']/following-sibling::select");
    private final By departmentSelect = By.xpath("//label[normalize-space()='Phòng ban']/following-sibling::select");
    private final By positionSelect = By.xpath("//label[normalize-space()='Chức vụ']/following-sibling::select");
    private final By specificDateInput = By.xpath("//label[normalize-space()='Ngày cụ thể']/following-sibling::input[@type='date']");

    // Nút "Lọc dữ liệu" (các report popup khác cũng dùng class này)
    private final By btnFilter = By.cssSelector("div.popup-container button.btn-search");

    private final By statsPanel = By.cssSelector(".stats-panel");
    private final By workdaysChartCanvas = By.cssSelector("app-chart-workdays canvas");
    private final By lateRateChartCanvas = By.cssSelector("app-chart-late-rate canvas");

    private final By detailTitle = By.cssSelector(".attendance-detail-card .card-title");

    public AttendanceStatisticsPopup(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waitForOpen() {
        wait.visible(title);
    }

    public String getTitle() {
        return wait.visible(title).getText();
    }

    public void close() {
        wait.click(closeBtn);
    }

    /** Click "Lọc dữ liệu" để áp dụng bộ lọc (nếu UI có nút này). */
    public void applyFilters() {
        if (driver.findElements(btnFilter).isEmpty()) {
            // Một số màn hình tự động lọc khi đổi select, không có nút.
            return;
        }
        wait.click(btnFilter);
    }

    public By timeRangeSelectBy() { return timeRangeSelect; }
    // Backward-compatible alias used by some tests
    public By timeTypeSelectBy() { return timeRangeSelect; }
    public By khoaSelectBy() { return khoaSelect; }
    public By departmentSelectBy() { return departmentSelect; }
    public By positionSelectBy() { return positionSelect; }
    public By specificDateInputBy() { return specificDateInput; }

    public void selectTimeRangeByVisibleText(String visibleText) {
        WebElement el = wait.visible(timeRangeSelect);
        new Select(el).selectByVisibleText(visibleText);
        wait.sleep(500);
    }

    public void selectFirstDepartmentIfAny() {
        WebElement el = wait.visible(departmentSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void selectFirstKhoaIfAny() {
        if (driver.findElements(khoaSelect).isEmpty()) return;
        WebElement el = wait.visible(khoaSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void selectFirstPositionIfAny() {
        WebElement el = wait.visible(positionSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void setSpecificDate(String yyyyMmDd) {
        WebElement el = wait.visible(specificDateInput);
        el.clear();
        el.sendKeys(yyyyMmDd);
        wait.sleep(800);
    }

    public void waitStatsVisible() {
        wait.visible(statsPanel);
    }

    public void waitChartsVisible() {
        wait.visible(workdaysChartCanvas);
        // late-rate chart can be empty state, so canvas may not exist. We'll not hard-fail here.
    }

    public void waitDetailTableVisible() {
        wait.visible(detailTitle);
    }
}
