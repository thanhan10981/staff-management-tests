package page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class DashboardFlashPopupPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public DashboardFlashPopupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // =================== REPORT PAGE ===================
    private final String REPORT_URL = "http://localhost:4200/reports";

    // ✅ XPATH THẬT của nút "Xem báo cáo" Dashboard tổng hợp nhanh (US 7.5)
    private final By btnDashboardViewReport = By.xpath("//div[5]//div[2]//button[1]");

    // =================== POPUP ===================
    private final By popupTitle = By.xpath("//h2[contains(normalize-space(),'Dashboard tổng hợp nhanh')]");
    private final By btnClose = By.cssSelector(".popup-close");

    // =================== KPI ===================
    private final By kpiCards = By.cssSelector(".quick-stats-grid .stat-card");
    private final By kpiValues = By.cssSelector(".quick-stats-grid .stat-card .stat-value");

    // =================== CHART ===================
    private final By canvasCharts = By.cssSelector("canvas");

    // =====================================================
    // OPEN POPUP
    // =====================================================
    public void openDashboardPopup() {
        driver.get(REPORT_URL);

        // ✅ chờ đúng nút xuất hiện
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(btnDashboardViewReport));

        // ✅ scroll tới nút
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

        // ✅ click chắc chắn
        clickElement(btnDashboardViewReport);

        // ✅ chờ đúng popup "Dashboard tổng hợp nhanh"
        wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle));
    }

    // =====================================================
    // CLICK SAFE
    // =====================================================
    private void clickElement(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (Exception e) {
            // fallback JS click
            WebElement element = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    // =====================================================
    // BASIC
    // =====================================================
    public boolean isPopupDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle)).isDisplayed();
    }

    public String getPopupTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle)).getText().trim();
    }

    public void closePopup() {
        clickElement(btnClose);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(popupTitle));
    }

    // =====================================================
    // KPI
    // =====================================================
    public int getKpiCardCount() {
        return driver.findElements(kpiCards).size();
    }

    public List<WebElement> getKpiValues() {
        return driver.findElements(kpiValues);
    }

    // =====================================================
    // CHART
    // =====================================================
    public boolean hasAtLeast2Charts() {
        return driver.findElements(canvasCharts).size() >= 2;
    }

    public int getCanvasCount() {
        return driver.findElements(canvasCharts).size();
    }

    // =====================================================
    // REFRESH
    // =====================================================
    public void refreshPage() {
        driver.navigate().refresh();
        wait.until(ExpectedConditions.presenceOfElementLocated(btnDashboardViewReport));
    }
}
