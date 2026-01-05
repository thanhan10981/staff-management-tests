package com.sms.automation.pages;

import com.sms.automation.utils.WaitUtils;
import com.sms.automation.utils.TextUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DepartmentEmployeeReportPopup {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By popupTitle = By.cssSelector("h2.popup-title");
    private final By closeButton = By.cssSelector("button.popup-close");

    private final By khoaSelect = By.xpath("//label[normalize-space()='Khoa']/following-sibling::select");
    private final By viTriSelect = By.xpath("//label[normalize-space()='Chức vụ']/following-sibling::select");
    private final By phongBanSelect = By.xpath("//label[normalize-space()='Phòng ban']/following-sibling::select");
    private final By dateInput = By.xpath("//label[normalize-space()='Ngày vào làm']/following-sibling::input[@type='date']");

    private final By applyButton = By.cssSelector("button.btn-search");
    private final By exportExcelBtn = By.cssSelector("button.btn-download");
    private final By printPdfBtn = By.cssSelector("button.btn-pdf");

    private final By tableRows = By.cssSelector(".table-body-scroll tbody tr");

    public DepartmentEmployeeReportPopup(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waitForOpen() {
        wait.visible(popupTitle);
    }

    public String getTitle() {
        return wait.visible(popupTitle).getText();
    }

    public void close() {
        wait.click(closeButton);
    }

    public void selectFirstKhoaIfAny() {
        WebElement selectEl = wait.visible(khoaSelect);
        Select sel = new Select(selectEl);

        // index 0 is usually 'Tất cả khoa'
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
        }
    }

    public void selectFirstViTriIfAny() {
        WebElement selectEl = wait.visible(viTriSelect);
        Select sel = new Select(selectEl);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
        }
    }

    public void selectFirstPhongBanIfAny() {
        WebElement selectEl = wait.visible(phongBanSelect);
        Select sel = new Select(selectEl);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
        }
    }

    public void setDate(String yyyyMmDd) {
        WebElement el = wait.visible(dateInput);
        el.clear();
        el.sendKeys(yyyyMmDd);
    }

    public void applyFilters() {
        wait.click(applyButton);
        // small wait for data refresh
        wait.sleep(700);
    }

    public int rowCount() {
        try {
            List<WebElement> rows = driver.findElements(tableRows);
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    // Backward-compatible alias used by some test classes
    public int getTableRowCount() {
        return rowCount();
    }

    public void exportExcel() {
        wait.click(exportExcelBtn);
    }

    public void printPdf() {
        wait.click(printPdfBtn);
    }

    // =========================
    // Helpers for additional HR test cases
    // =========================
    private String safeSelectedText(By selectBy) {
        try {
            Select sel = new Select(wait.visible(selectBy));
            String txt = sel.getFirstSelectedOption() == null ? "" : sel.getFirstSelectedOption().getText();
            return txt == null ? "" : txt.trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String getSelectedKhoaText() {
        return safeSelectedText(khoaSelect);
    }

    public String getSelectedPhongBanText() {
        return safeSelectedText(phongBanSelect);
    }

    public String getSelectedChucVuText() {
        return safeSelectedText(viTriSelect);
    }

    public List<String> getPhongBanOptionTexts() {
        List<String> out = new ArrayList<>();
        try {
            Select sel = new Select(wait.visible(phongBanSelect));
            for (WebElement opt : sel.getOptions()) {
                String t = opt.getText();
                if (t != null) out.add(t.trim());
            }
        } catch (Exception ignored) {}
        return out;
    }

    /**
     * Tries to read a "Tổng ..." label inside the popup and extract the first integer.
     * Returns empty if not found.
     */
    public Optional<Integer> tryGetTotalEmployeesFromSummary() {
        try {
            List<WebElement> candidates = driver.findElements(By.cssSelector("div.popup-container *"));
            Pattern p = Pattern.compile("(\\d+)");
            for (WebElement el : candidates) {
                String txt = el.getText();
                if (txt == null) continue;
                String t = txt.trim();
                if (t.isEmpty()) continue;
                String norm = TextUtils.normalize(t);
                if (!norm.contains("tong") && !norm.contains("so luong") && !norm.contains("nhan su")) continue;
                Matcher m = p.matcher(t);
                if (m.find()) {
                    return Optional.of(Integer.parseInt(m.group(1)));
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }
}
