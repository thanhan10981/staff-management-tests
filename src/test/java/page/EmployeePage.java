package page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class EmployeePage {

    private WebDriver driver;
    private WebDriverWait wait;

    public EmployeePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private final String EMP_URL = "http://localhost:4200/employees";

    // ===== TITLE =====
    private final By pageTitle = By.cssSelector("h2.title");

    // ===== STAT CARDS =====
    // theo HTML: 4 card trong .stats (success/info/remove/add)
    private final By cardTotal = By.cssSelector(".stats .card.success .value");
    private final By cardActive = By.cssSelector(".stats .card.info .value");
    private final By cardResigned = By.cssSelector(".stats .card.remove .value");
    private final By cardNew = By.cssSelector(".stats .card.add .value");

    // ===== FILTERS =====
    private final By searchInput = By.cssSelector(".search-box input");
    private final By khoaSelect = By.cssSelector("select[(ngModel)]"); // fallback nếu cần
    private final By selectKhoa = By.cssSelector("select[(ngModel)]"); // (không reliable)
    // dùng nth-child theo layout filters
    private final By khoaDropdown = By.cssSelector(".filters select:nth-of-type(1)");
    private final By viTriDropdown = By.cssSelector(".filters select:nth-of-type(2)");
    private final By trangThaiDropdown = By.cssSelector(".filters select:nth-of-type(3)");

    // ===== TABLE =====
    private final By tableHeaders = By.cssSelector(".employee-table table thead th");
    private final By tableRows = By.cssSelector(".employee-table table tbody tr");
    private final By headerCheckAll = By.cssSelector("input.checkall");

    // checkbox từng dòng (cột đầu)
    private final By rowCheckboxes = By.cssSelector(".employee-table table tbody tr td:first-child input[type='checkbox']");

    // ===== DELETE MULTI BUTTON =====
    private final By btnDeleteMulti = By.cssSelector(".employee-table .btn.delete-multi");

    // ===== ACTION MENU =====
    private final By actionIcons = By.cssSelector(".action-cell .action-icon"); // icon 3 chấm
    private final By actionMenu = By.cssSelector(".action-menu.show");
    private final By menuView = By.cssSelector(".action-menu.show .menu-item.view");
    private final By menuEdit = By.cssSelector(".action-menu.show .menu-item.edit");
    private final By menuDelete = By.cssSelector(".action-menu.show .menu-item.delete");

    // ===== PAGINATION INFO =====
    private final By listCountLabel = By.cssSelector(".employee-table h3 span"); // "(X nhân viên)"

    // =====================================================
    // OPEN
    // =====================================================
    public void open() {
        driver.get(EMP_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle));
    }

    public boolean isAtEmployeePage() {
        return driver.getCurrentUrl().contains("/employees");
    }

    // =====================================================
    // STATS
    // =====================================================
    public int getTotalCard() {
        return parseIntSafe(driver.findElement(cardTotal).getText());
    }

    public int getActiveCard() {
        return parseIntSafe(driver.findElement(cardActive).getText());
    }

    public int getResignedCard() {
        return parseIntSafe(driver.findElement(cardResigned).getText());
    }

    public int getNewCard() {
        return parseIntSafe(driver.findElement(cardNew).getText());
    }

    // =====================================================
    // TABLE
    // =====================================================
    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public int getHeaderCount() {
        return driver.findElements(tableHeaders).size();
    }

    public boolean hasHeaderText(String expected) {
        List<WebElement> headers = driver.findElements(tableHeaders);
        return headers.stream().anyMatch(h -> h.getText().trim().equalsIgnoreCase(expected.trim()));
    }

    // =====================================================
    // FILTER ACTIONS
    // =====================================================
    public void typeSearch(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        waitShort();
    }

    public void selectKhoaByIndex(int index) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(khoaDropdown));
        new Select(dropdown).selectByIndex(index);
        waitShort();
    }

    public void selectViTriByIndex(int index) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(viTriDropdown));
        new Select(dropdown).selectByIndex(index);
        waitShort();
    }

    public void selectTrangThaiByText(String text) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(trangThaiDropdown));
        new Select(dropdown).selectByVisibleText(text);
        waitShort();
    }

    public void resetFilters() {
        // reset = clear search + set all dropdown về option đầu (index 0)
        typeSearch("");
        selectKhoaByIndex(0);
        selectViTriByIndex(0);
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(trangThaiDropdown));
        new Select(dropdown).selectByIndex(0);
        waitShort();
    }

    // =====================================================
    // CHECKBOX MULTI SELECT
    // =====================================================
    public void clickFirstRowCheckbox() {
        List<WebElement> boxes = driver.findElements(rowCheckboxes);
        if (boxes.isEmpty()) throw new RuntimeException("Không có checkbox dòng nào!");
        boxes.get(0).click();
        waitShort();
    }

    public void clickSecondRowCheckbox() {
        List<WebElement> boxes = driver.findElements(rowCheckboxes);
        if (boxes.size() < 2) throw new RuntimeException("Không có đủ checkbox dòng 2!");
        boxes.get(1).click();
        waitShort();
    }

    public void checkAllRows() {
        WebElement checkAll = wait.until(ExpectedConditions.elementToBeClickable(headerCheckAll));
        checkAll.click();
        waitShort();
    }

    public boolean isDeleteMultiDisabled() {
        return !driver.findElement(btnDeleteMulti).isEnabled();
    }

    public String getDeleteMultiText() {
        return driver.findElement(btnDeleteMulti).getText().trim();
    }

    // =====================================================
    // ACTION MENU
    // =====================================================
    public void openActionMenuFirstRow() {
        List<WebElement> icons = driver.findElements(actionIcons);
        if (icons.isEmpty()) throw new RuntimeException("Không có action icon 3 chấm!");
        icons.get(0).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(actionMenu));
    }

    public boolean isMenuViewVisible() {
        return driver.findElements(menuView).size() > 0;
    }

    public boolean isMenuEditVisible() {
        return driver.findElements(menuEdit).size() > 0;
    }

    public boolean isMenuDeleteVisible() {
        return driver.findElements(menuDelete).size() > 0;
    }

    // =====================================================
    // HELPER
    // =====================================================
    private int parseIntSafe(String text) {
        try {
            return Integer.parseInt(text.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private void waitShort() {
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
    }
}
