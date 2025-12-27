package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class AttendancePage {

    WebDriver driver;

    // ===== Thông tin nhân viên =====
    By employeeName = By.cssSelector(".user-info .name");
    By employeeRole = By.cssSelector(".user-info .role");

    // ===== Đồng hồ hệ thống =====
    By systemClock = By.cssSelector(".live-clock .time");

    // ===== Ca làm việc =====
    By shiftName = By.cssSelector(".shift-detail h4");
    By shiftTimeRange = By.cssSelector(".shift-detail .time-range");

    // ===== Chấm công =====
    By checkinTime = By.xpath("//strong[text()='Giờ vào']/following-sibling::p");
    By checkoutTime = By.xpath("//strong[text()='Giờ ra']/following-sibling::p");

    By checkinButton = By.cssSelector("button.btn-checkin");
    By checkoutButton = By.cssSelector("button.btn-checkout");

    // ===== Popup QR =====
    By showQrBtn = By.cssSelector("button.btn-qr");
    By qrPopup = By.cssSelector("app-qr-popup"); // hoặc ".qr-modal" nếu FE dùng class

    // ===== Toast =====
    By toastMessage = By.cssSelector("div[style*='position:fixed']"); // dựa trên style showToast

    public AttendancePage(WebDriver driver) {
        this.driver = driver;
    }

    // ===== Getter thông tin =====
    public String getEmployeeName() {
        return driver.findElement(employeeName).getText();
    }

    public String getEmployeeRole() {
        return driver.findElement(employeeRole).getText();
    }

    public String getSystemClock() {
        return driver.findElement(systemClock).getText();
    }

    public String getShiftName() {
        return driver.findElement(shiftName).getText();
    }

    public String getShiftTimeRange() {
        return driver.findElement(shiftTimeRange).getText();
    }

    public String getCheckInTime() {
        return driver.findElement(checkinTime).getText();
    }

    public String getCheckOutTime() {
        return driver.findElement(checkoutTime).getText();
    }

    // ===== QR Popup =====
    public void openQrPopup() {
        driver.findElement(showQrBtn).click();
    }

    public boolean isQrPopupDisplayed() {
        return driver.findElements(qrPopup).size() > 0;
    }

    // ===== Chấm công =====
    public void clickCheckInButton() {
        driver.findElement(checkinButton).click();
    }

    public void clickCheckOutButton() {
        driver.findElement(checkoutButton).click();
    }

    public boolean isCheckInButtonDisabled() {
        return driver.findElement(checkinButton).getAttribute("disabled") != null;
    }

    public boolean isCheckOutButtonDisabled() {
        return driver.findElement(checkoutButton).getAttribute("disabled") != null;
    }

    public String getCheckInButtonText() {
        return driver.findElement(checkinButton).getText();
    }

    public String getCheckOutButtonText() {
        return driver.findElement(checkoutButton).getText();
    }

    public String getToastMessage() {
        try {
            Thread.sleep(500); // wait toast hiển thị
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return driver.findElement(toastMessage).getText();
    }


    public void clickCheckInOut() {
        driver.findElement(checkinButton).click();
    }

    // ===== Lịch sử chấm công =====
    By historyTableRows = By.cssSelector("table.attendance-history tbody tr");
    By historyDate = By.cssSelector("td.date");
    By historyShift = By.cssSelector("td.shift");
    By historyCheckIn = By.cssSelector("td.checkin");
    By historyCheckOut = By.cssSelector("td.checkout");
    By historyStatus = By.cssSelector("td.status");
    By historyWorkHour = By.cssSelector("td.work-hour");

    // ===== Lịch sử chấm công =====
    public List<WebElement> getHistoryRows() {
        return driver.findElements(historyTableRows);
    }

    public String getHistoryDate(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyDate).getText();
    }

    public String getHistoryShift(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyShift).getText();
    }

    public String getHistoryCheckIn(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyCheckIn).getText();
    }

    public String getHistoryCheckOut(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyCheckOut).getText();
    }

    public String getHistoryStatus(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyStatus).getText();
    }

    public String getHistoryWorkHour(int rowIndex) {
        return getHistoryRows().get(rowIndex).findElement(historyWorkHour).getText();
    }

    // ===== Thống kê tháng =====
// ===== Thống kê tháng =====
    By monthDropdown = By.cssSelector(".month-selector select:nth-child(1)");
    By yearDropdown = By.cssSelector(".month-selector select:nth-child(2)");

    // Tổng ngày & tổng giờ
    By totalWorkDays = By.xpath("//div[@class='stat-item']//div[text()='Tổng ngày làm']/following-sibling::div");
    By totalWorkHours = By.xpath("//div[@class='large-stat']//div[@class='value']");

    // Select Month bằng text "Tháng X"
    public void selectMonth(int month) {
        WebElement dropdown = driver.findElement(monthDropdown);
        dropdown.findElement(By.xpath(".//option[text()='Tháng " + month + "']")).click();
    }

    // Lấy giá trị đang chọn
    public int getSelectedMonth() {
        return Integer.parseInt(driver.findElement(monthDropdown).getAttribute("value"));
    }

    // Select Year
    public void selectYear(int year) {
        WebElement dropdown = driver.findElement(yearDropdown);
        dropdown.findElement(By.xpath(".//option[text()='" + year + "']")).click();
    }

    // Lấy giá trị đang chọn
    public int getSelectedYear() {
        return Integer.parseInt(driver.findElement(yearDropdown).getAttribute("value"));
    }

    // Tổng ngày & giờ
    public String getTotalWorkDays() {
        return driver.findElement(totalWorkDays).getText();
    }

    public String getTotalWorkHours() {
        return driver.findElement(totalWorkHours).getText();
    }

    By createQrButton = By.xpath("//div[strong[text()='Tạo mã QR hôm nay']]");
    By showQrButton = By.cssSelector("button.btn-qr");

    // Thông tin nhân viên trong popup QR
    By qrEmployeeName = By.cssSelector("app-qr-popup .employee-name"); // giả sử có class này
    By qrEmployeeRole = By.cssSelector("app-qr-popup .employee-role"); // giả sử có class này
    By qrEmployeeDept = By.cssSelector("app-qr-popup .employee-department"); // giả sử có class này
    By qrCountdown = By.cssSelector("app-qr-popup .remaining-time"); // giả sử hiển thị thời gian
    // ===== QR Actions =====
    public void clickCreateQrButton() {
        driver.findElement(createQrButton).click();
    }

    public void clickShowQrButton() {
        driver.findElement(showQrButton).click();
    }


    public String getQrEmployeeName() {
        return driver.findElement(qrEmployeeName).getText();
    }

    public String getQrEmployeeRole() {
        return driver.findElement(qrEmployeeRole).getText();
    }

    public String getQrEmployeeDepartment() {
        return driver.findElement(qrEmployeeDept).getText();
    }

    public String getQrCountdown() {
        return driver.findElement(qrCountdown).getText();
    }

    // ===== QR & checkin =====
    By checkInTime = By.xpath("//div[strong[text()='Giờ vào']]/p");
    By checkOutTime = By.xpath("//div[strong[text()='Giờ ra']]/p");
    By checkInButton = By.cssSelector("button.btn-checkin");

}
