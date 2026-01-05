package page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class SalaryAllowanceReportPopupPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public SalaryAllowanceReportPopupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // =================== REPORT PAGE ===================
    private final String REPORT_URL = "http://localhost:4200/reports";

    // ✅ XPATH đúng nút "Xem báo cáo" của card Báo cáo lương & phụ cấp (US 7.4)
    private final By btnSalaryAllowanceViewReport = By.xpath("//div[4]//div[2]//button[1]");

    // =================== POPUP ===================
    private final By popupTitle = By.xpath("//h2[contains(text(),'Báo cáo lương') or contains(text(),'lương & phụ cấp')]");
    private final By btnClose = By.cssSelector(".close-btn");
    private final By btnFilter = By.cssSelector(".btn-filter");

    // =================== FILTER SELECT ===================
    private final By periodSelect = By.xpath("//label[contains(text(),'Thời gian')]/following-sibling::select");
    private final By departmentSelect = By.xpath("//label[contains(text(),'Phòng ban')]/following-sibling::select");
    private final By roleSelect = By.xpath("//label[contains(text(),'Chức vụ')]/following-sibling::select");

    // =================== KPI ===================
    private final By kpiValues = By.cssSelector(".summary-card h3");

    // =================== CHART ===================
    private final By canvasCharts = By.cssSelector("canvas");

    // =================== TABLE ===================
    private final By tableRows = By.cssSelector(".salary-table tbody tr");
    private final By noDataRow = By.xpath("//td[contains(text(),'Không có dữ liệu')]");

    // =====================================================
    // OPEN POPUP
    // =====================================================
    public void openSalaryAllowancePopup() {
        driver.get(REPORT_URL);

        // ✅ chờ nút đúng xuất hiện
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(btnSalaryAllowanceViewReport));

        // scroll tới nút
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

        // click chắc chắn
        clickElement(btnSalaryAllowanceViewReport);

        // ✅ chờ đúng popup hiện lên
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle));
    }

    // =====================================================
    // CLICK SAFE
    // =====================================================
    private void clickElement(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (Exception e) {
            // fallback JS click (nếu bị overlay che)
            WebElement element = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public boolean isPopupDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle)).isDisplayed();
    }

    public void closePopup() {
        clickElement(btnClose);
    }

    // =====================================================
    // FILTER
    // =====================================================
    public void selectPeriodByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(periodSelect));
        new Select(e).selectByValue(value);
    }

    public void selectDepartmentByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(departmentSelect));
        new Select(e).selectByValue(value);
    }

    public void selectRoleByValue(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(roleSelect));
        new Select(e).selectByValue(value);
    }

    public void clickFilter() {
        clickElement(btnFilter);
        waitForDataLoaded();
    }

    /** ✅ Chờ dữ liệu load: KPI + (bảng có row hoặc no-data) */
    private void waitForDataLoaded() {
        wait.until(driver -> {
            boolean kpiOk = driver.findElements(kpiValues).size() >= 1;
            boolean hasRow = driver.findElements(tableRows).size() > 0;
            boolean noData = driver.findElements(noDataRow).size() > 0;
            return kpiOk && (hasRow || noData);
        });
    }

    // =====================================================
    // KPI
    // =====================================================
    public int getKpiCount() {
        return driver.findElements(kpiValues).size();
    }

    public List<WebElement> getKpiValues() {
        return driver.findElements(kpiValues);
    }

    // =====================================================
    // TABLE
    // =====================================================
    public int getTableRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean isNoDataDisplayed() {
        return driver.findElements(noDataRow).size() > 0;
    }

    // =====================================================
    // CHART
    // =====================================================
    public boolean hasAtLeast2Charts() {
        return driver.findElements(canvasCharts).size() >= 2;
    }

    public boolean isBarChartDisplayed() {
        return hasAtLeast2Charts();
    }

    public boolean isDonutChartDisplayed() {
        return hasAtLeast2Charts();
    }
}
