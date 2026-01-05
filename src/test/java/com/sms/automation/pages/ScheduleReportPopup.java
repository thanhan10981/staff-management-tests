package com.sms.automation.pages;

import com.sms.automation.utils.TextUtils;
import com.sms.automation.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScheduleReportPopup {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By title = By.cssSelector("h2.popup-title");
    private final By closeBtn = By.cssSelector("button.popup-close");

    private final By timeSelect = By.xpath("//label[normalize-space()='Thời gian']/following-sibling::select");
    private final By khoaSelect = By.xpath("//label[normalize-space()='Khoa']/following-sibling::select");
    private final By phongBanSelect = By.xpath("//label[normalize-space()='Phòng ban']/following-sibling::select");
    private final By viTriSelect = By.xpath("//label[normalize-space()='Chức vụ']/following-sibling::select");
    private final By caSelect = By.xpath("//label[normalize-space()='Ca làm']/following-sibling::select");

    private final By applyBtn = By.cssSelector("button.btn-search");
    private final By exportExcelBtn = By.cssSelector("button.btn-download");
    private final By printPdfBtn = By.cssSelector("button.btn-pdf");

    private final By table = By.cssSelector(".employee-table table");
    private final By tableRows = By.cssSelector(".employee-table tbody tr");

    public ScheduleReportPopup(WebDriver driver) {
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

    public void selectTimeByValue(String value) {
        WebElement el = wait.visible(timeSelect);
        new Select(el).selectByValue(value);
        wait.sleep(500);
    }

    public void selectFirstKhoaIfAny() {
        WebElement el = wait.visible(khoaSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(800);
        }
    }

    public void selectFirstPhongBanIfAny() {
        WebElement el = wait.visible(phongBanSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void selectFirstViTriIfAny() {
        WebElement el = wait.visible(viTriSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void selectFirstCaIfAny() {
        WebElement el = wait.visible(caSelect);
        Select sel = new Select(el);
        if (sel.getOptions().size() > 1) {
            sel.selectByIndex(1);
            wait.sleep(500);
        }
    }

    public void applyFilters() {
        wait.click(applyBtn);
        wait.sleep(900);
        wait.visible(table);
    }

    public int rowCount() {
        try {
            List<WebElement> rows = driver.findElements(tableRows);
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public void exportExcel() {
        wait.click(exportExcelBtn);
    }

    public void printPdf() {
        wait.click(printPdfBtn);
    }

    // =========================
    // Helpers for additional Schedule test cases
    // =========================

    public String getSelectedTimeRangeText() {
        try {
            // NOTE: locator field name is timeSelect (id="timeRange")
            Select sel = new Select(wait.visible(timeSelect));
            return sel.getFirstSelectedOption().getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Backward-compatible alias used by some tests.
     */
    public void selectFirstCaLamIfAny() {
        selectFirstCaIfAny();
    }

    /**
     * Backward-compatible alias used by some tests.
     */
    public String getSelectedCaLamText() {
        return getSelectedCaText();
    }

    public String getSelectedCaText() {
        try {
            Select sel = new Select(wait.visible(caSelect));
            return sel.getFirstSelectedOption().getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public List<String> getPhongBanOptionTexts() {
        List<String> out = new ArrayList<>();
        try {
            Select sel = new Select(wait.visible(phongBanSelect));
            for (WebElement opt : sel.getOptions()) {
                if (opt == null) continue;
                String t = opt.getText() == null ? "" : opt.getText().trim();
                if (!t.isEmpty()) out.add(t);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /**
     * Tries to detect summary cards/summary section by looking for common keywords.
     * Kept intentionally broad to work across minor UI changes.
     */
    public boolean hasSummarySection() {
        try {
            WebElement root = driver.findElement(By.cssSelector("div.popup-container"));
            String text = TextUtils.normalize(root.getText());
            // common Vietnamese keywords
            return text.contains("tong") && (text.contains("ca") || text.contains("lich") || text.contains("nhan vien"));
        } catch (Exception e) {
            try {
                String norm = TextUtils.normalize(driver.getPageSource());
                return norm.contains("tong") && (norm.contains("ca") || norm.contains("lich") || norm.contains("nhan vien"));
            } catch (Exception ignored) {
                return false;
            }
        }
    }

    /**
     * Best-effort parse a total number near a keyword (e.g., 'Tổng ca trực').
     */
    public Optional<Integer> tryParseTotalNear(String keyword) {
        try {
            String normKey = TextUtils.normalize(keyword);
            String norm = TextUtils.normalize(driver.getPageSource());
            int idx = norm.indexOf(normKey);
            if (idx < 0) return Optional.empty();
            String slice = norm.substring(idx, Math.min(norm.length(), idx + 120));
            Matcher m = Pattern.compile("(\\d+)").matcher(slice);
            if (m.find()) {
                return Optional.of(Integer.parseInt(m.group(1)));
            }
        } catch (Exception ignored) {
        }
        return Optional.empty();
    }
}
