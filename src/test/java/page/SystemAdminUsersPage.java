package page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class SystemAdminUsersPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public SystemAdminUsersPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private final String SYSTEM_URL = "http://localhost:4200/system";

    // Header
    private final By pageTitle = By.xpath("//h1[contains(text(),'Quản trị hệ thống')]");
    private final By totalUsersText = By.cssSelector(".total-user b");

    // Filters
    private final By filterRoleSelect = By.cssSelector(".filter-bar select:nth-child(1)");
    private final By filterPermissionSelect = By.cssSelector(".filter-bar select:nth-child(2)");

    // Table
    private final By tableHeaders = By.cssSelector("table.user-table thead th");
    private final By tableRows = By.cssSelector("table.user-table tbody tr");

    // Add button
    private final By btnAddUser = By.cssSelector(".btn-primary");

    // Modal
    private final By modalOverlay = By.cssSelector(".modal-overlay");
    private final By modalTitle = By.cssSelector(".modal h3");
    private final By inputUsername = By.cssSelector("input[formcontrolname='tenDangNhap']");
    private final By inputPassword = By.cssSelector("input[formcontrolname='matKhau']");
    private final By selectRole = By.cssSelector("select[formcontrolname='vaiTro']");
    private final By btnCancelModal = By.cssSelector(".modal .btn-cancel");
    private final By btnSubmitModal = By.cssSelector(".modal .btn-primary");

    // Action icons
    private final By iconEdit = By.cssSelector(".icon.update");
    private final By iconDelete = By.cssSelector(".icon.delete");

    // Confirm delete
    private final By confirmOverlay = By.cssSelector(".confirm-overlay");
    private final By btnConfirmDelete = By.cssSelector(".btn-danger");
    private final By btnCancelDelete = By.cssSelector(".confirm-actions .btn-cancel");

    // Toast
    private final By toast = By.cssSelector(".toast");

    // =====================================================
    // OPEN
    // =====================================================
    public void open() {
        driver.get(SYSTEM_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle));
    }

    public boolean isAtUsersPage() {
        return driver.getCurrentUrl().contains("/system");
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

    public int getTotalUsersFromUI() {
        return Integer.parseInt(driver.findElement(totalUsersText).getText().trim());
    }

    // =====================================================
    // FILTER
    // =====================================================
    public void filterByRole(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(filterRoleSelect));
        new Select(e).selectByValue(value);
        waitForTableStable();
    }

    public void filterByPermission(String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(filterPermissionSelect));
        new Select(e).selectByValue(value);
        waitForTableStable();
    }

    public void resetFilter() {
        new Select(driver.findElement(filterRoleSelect)).selectByValue("");
        new Select(driver.findElement(filterPermissionSelect)).selectByValue("");
        waitForTableStable();
    }

    private void waitForTableStable() {
        wait.until(driver -> driver.findElements(tableRows).size() >= 0);
    }

    // =====================================================
    // MODAL
    // =====================================================
    public void openAddModal() {
        driver.findElement(btnAddUser).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalOverlay));
    }

    public void openEditModalFirstRow() {
        List<WebElement> edits = driver.findElements(iconEdit);
        if (edits.size() == 0) throw new RuntimeException("Không có icon edit!");
        edits.get(0).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalOverlay));
    }

    public String getModalTitle() {
        return driver.findElement(modalTitle).getText().trim();
    }

    public void fillUsername(String username) {
        WebElement u = driver.findElement(inputUsername);
        u.clear();
        u.sendKeys(username);
    }

    public void fillPassword(String pw) {
        WebElement p = driver.findElement(inputPassword);
        p.clear();
        p.sendKeys(pw);
    }

    public void selectRoleValue(String value) {
        new Select(driver.findElement(selectRole)).selectByValue(value);
    }

    public void submitModal() {
        driver.findElement(btnSubmitModal).click();
    }

    public void cancelModal() {
        driver.findElement(btnCancelModal).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalOverlay));
    }

    // =====================================================
    // DELETE
    // =====================================================
    public void deleteFirstRow() {
        List<WebElement> dels = driver.findElements(iconDelete);
        if (dels.size() == 0) throw new RuntimeException("Không có icon delete!");
        dels.get(0).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmOverlay));
    }

    public void confirmDelete() {
        driver.findElement(btnConfirmDelete).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmOverlay));
    }

    public void cancelDelete() {
        driver.findElement(btnCancelDelete).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmOverlay));
    }

    // =====================================================
    // TOAST
    // =====================================================
    public boolean isToastDisplayed() {
        return driver.findElements(toast).size() > 0;
    }

    public String getToastMessage() {
        return driver.findElement(toast).getText().trim();
    }
}
