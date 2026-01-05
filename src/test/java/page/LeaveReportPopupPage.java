package page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class LeaveReportPopupPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public LeaveReportPopupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    // =================== REPORT PAGE ===================
    private String REPORT_URL = "http://localhost:4200/reports";

    // ✅ NÚT XEM BÁO CÁO NGHỈ PHÉP (XPath thật bạn đưa)
    private By btnViewLeaveReport = By.xpath("//div[3]//div[2]//button[1]");

    // =================== POPUP ===================
    private By popupTitle = By.xpath("//h2[contains(normalize-space(),'Báo cáo nghỉ phép')]");
    private By btnClose = By.cssSelector(".btn-close");
    private By btnFilter = By.cssSelector(".btn-search");

    // =================== FILTER ===================
    private By periodSelect = By.xpath("//label[contains(text(),'Năm')]/following-sibling::select");
    private By departmentSelect = By.xpath("//label[contains(text(),'Phòng ban')]/following-sibling::select");
    private By leaveTypeSelect = By.xpath("//label[contains(text(),'Loại nghỉ phép')]/following-sibling::select");

    // =================== STATS PANEL ===================
    private By statValues = By.cssSelector(".stat-card .value");

    // =================== EXPORT ===================
    private By btnExportPdf = By.cssSelector(".btn.pdf");
    private By btnExportExcel = By.cssSelector(".btn.excel");

    // =================== TABLE ===================
    private By tableRows = By.cssSelector(".leave-detail-card tbody tr");
    private By noDataRow = By.xpath("//tbody/tr/td[contains(text(),'Không có dữ liệu')]");

    // =====================================================
    // OPEN POPUP
    // =====================================================
    public void openLeaveReportPopup() {
        driver.get(REPORT_URL);

        // scroll để tránh click fail
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(btnViewLeaveReport));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

        wait.until(ExpectedConditions.elementToBeClickable(btnViewLeaveReport)).click();

        // ✅ đảm bảo đúng popup nghỉ phép
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle));

        waitForDataLoaded();
    }

    public boolean isPopupDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle)).isDisplayed();
    }

    public void closePopup() {
        wait.until(ExpectedConditions.elementToBeClickable(btnClose)).click();
    }

    // =====================================================
    // FILTER ACTION
    // =====================================================
    public void selectPeriodByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(periodSelect));
        new Select(e).selectByValue(value); // THANG_NAY / QUY_NAY / NAM_NAY
    }

    public void selectDepartmentByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(departmentSelect));
        new Select(e).selectByValue(value);
    }

    public void selectLeaveTypeByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(leaveTypeSelect));
        new Select(e).selectByValue(value);
    }

    public void clickFilter() {
        wait.until(ExpectedConditions.elementToBeClickable(btnFilter)).click();
        waitForDataLoaded();
    }

    // =====================================================
    // WAIT LOAD DATA
    // =====================================================
    private void waitForDataLoaded() {
        wait.until(driver -> {
            boolean statsOk = driver.findElements(statValues).size() >= 3;
            boolean hasRow = driver.findElements(tableRows).size() > 0;
            boolean noData = driver.findElements(noDataRow).size() > 0;
            return statsOk && (hasRow || noData);
        });
    }

    // =====================================================
    // GETTERS
    // =====================================================
    public int getStatsCount() {
        return driver.findElements(statValues).size();
    }

    public List<WebElement> getStatValues() {
        return driver.findElements(statValues);
    }

    public int getTableRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean isNoDataDisplayed() {
        return driver.findElements(noDataRow).size() > 0;
    }

    public boolean isExportPdfDisplayed() {
        return driver.findElement(btnExportPdf).isDisplayed();
    }

    public boolean isExportExcelDisplayed() {
        return driver.findElement(btnExportExcel).isDisplayed();
    }
}
