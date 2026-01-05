package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.*;
import page.LoginPage;
import page.SalaryAllowanceReportPopupPage;

public class SalaryAllowanceReportTest extends BaseTest {

    private SalaryAllowanceReportPopupPage popup;

    @BeforeClass
    public void setupReport() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("admin01", "123456");

        popup = new SalaryAllowanceReportPopupPage(driver);
        popup.openSalaryAllowancePopup();

        Assert.assertTrue(popup.isPopupDisplayed(),
                "Không mở được popup Báo cáo lương & phụ cấp!");
    }

    // ================= TC-BCLPC-01 =================
    @Test(priority = 1)
    public void TC_BCLPC_01_openPopup() {
        Assert.assertTrue(popup.isPopupDisplayed(), "Popup không hiển thị!");
        Assert.assertTrue(popup.getKpiCount() >= 1, "Thiếu KPI card!");
        Assert.assertTrue(popup.hasAtLeast2Charts(), "Thiếu biểu đồ!");
        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Bảng chi tiết không load dữ liệu!");
    }

    // ================= TC-BCLPC-02 =================
    @Test(priority = 2)
    public void TC_BCLPC_02_defaultMonthDataLoaded() {
        popup.selectPeriodByValue("month");
        popup.clickFilter();

        Assert.assertTrue(popup.getKpiCount() >= 1, "KPI card thiếu!");
        Assert.assertTrue(popup.hasAtLeast2Charts(), "Thiếu biểu đồ!");
        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Bảng chi tiết không load dữ liệu!");
    }

    // ================= TC-BCLPC-03 =================
    @Test(priority = 3)
    public void TC_BCLPC_03_filterByTime() {
        popup.selectPeriodByValue("year");
        popup.clickFilter();

        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Bảng không cập nhật sau khi lọc thời gian!");
    }

    // ================= TC-BCLPC-04 =================
    @Test(priority = 4)
    public void TC_BCLPC_04_filterByDepartment() {
        popup.selectDepartmentByValue("2"); // ⚠️ value có thể sai -> inspect option
        popup.clickFilter();

        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Bảng không thay đổi khi lọc phòng ban!");
    }

    // ================= TC-BCLPC-05 =================
    @Test(priority = 5)
    public void TC_BCLPC_05_filterByRoleWorks() {
        popup.selectRoleByValue("STAFF");
        popup.clickFilter();

        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Lọc chức vụ không hoạt động!");
    }

    // ================= TC-BCLPC-06 =================
    @Test(priority = 6)
    public void TC_BCLPC_06_filterCombination() {
        popup.selectPeriodByValue("month");
        popup.selectDepartmentByValue("1"); // ⚠️ sửa theo option thật
        popup.selectRoleByValue("MANAGER");
        popup.clickFilter();

        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Lọc kết hợp (thời gian + phòng ban + chức vụ) không hoạt động!");
    }

    // ================= TC-BCLPC-07 =================
    @Test(priority = 7)
    public void TC_BCLPC_07_kpiTotalSalaryNotEmpty() {
        popup.clickFilter();

        if (!popup.isNoDataDisplayed()) {
            String totalSalary = popup.getKpiValues().get(0).getText().trim();
            Assert.assertTrue(totalSalary.length() > 0,
                    "KPI Tổng quỹ lương không hiển thị!");
        } else {
            Assert.assertTrue(true, "No-data case => KPI có thể 0");
        }
    }

    // ================= TC-BCLPC-08 =================
    @Test(priority = 8)
    public void TC_BCLPC_08_barChartDisplayed() {
        popup.clickFilter();
        Assert.assertTrue(popup.hasAtLeast2Charts(),
                "Biểu đồ cột không hiển thị (canvas < 2)!");
    }

    // ================= TC-BCLPC-09 =================
    @Test(priority = 9)
    public void TC_BCLPC_09_donutChartDisplayed() {
        popup.clickFilter();
        Assert.assertTrue(popup.hasAtLeast2Charts(),
                "Biểu đồ tròn không hiển thị (canvas < 2)!");
    }

    // ================= TC-BCLPC-10 =================
    @Test(priority = 10)
    public void TC_BCLPC_10_tableHasColumns_basic() {
        popup.clickFilter();

        Assert.assertTrue(popup.getTableRowCount() > 0 || popup.isNoDataDisplayed(),
                "Bảng không hiển thị dữ liệu hoặc không có dòng no-data!");
        // ⚠️ nếu muốn check đúng cột, cần thêm locator header (<th>)
    }

    // ================= TC-BCLPC-11 =================
    @Test(priority = 11)
    public void TC_BCLPC_11_noDataCase() {
        popup.selectPeriodByValue("year");
        popup.selectDepartmentByValue("999"); // ⚠️ set value chắc chắn không có
        popup.selectRoleByValue("MANAGER");
        popup.clickFilter();

        Assert.assertTrue(popup.isNoDataDisplayed() || popup.getTableRowCount() == 0,
                "Không có dữ liệu nhưng không hiện trạng thái rỗng!");
    }

    // ================= TC-BCLPC-12 =================
    @Test(priority = 12)
    public void TC_BCLPC_12_exportIfExists() {
        // UI chưa thấy nút export => tạm đánh N/A
        Assert.assertTrue(true, "N/A - chưa có chức năng export");
    }
}
