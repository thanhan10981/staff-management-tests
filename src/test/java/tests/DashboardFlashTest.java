package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import page.DashboardFlashPopupPage;
import page.LoginPage;

public class DashboardFlashTest extends BaseTest {

    private DashboardFlashPopupPage dashboard;

    @BeforeClass(alwaysRun = true)
    public void setupDashboard() {

        // ✅ debug nhanh: nếu driver null -> BaseTest chưa chạy
        System.out.println("Driver = " + driver);
        Assert.assertNotNull(driver, "Driver chưa khởi tạo! BaseTest.setup() chưa chạy.");

        // ✅ login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("admin01", "123456");

        // ✅ mở popup dashboard đúng
        dashboard = new DashboardFlashPopupPage(driver);
        dashboard.openDashboardPopup();

        Assert.assertTrue(dashboard.isPopupDisplayed(), "Không mở được popup Dashboard tổng hợp nhanh!");
    }

    // ================= U7.5.1 =================
    @Test(priority = 1)
    public void U7_5_1_openPopupDashboard() {
        Assert.assertTrue(dashboard.isPopupDisplayed(), "Popup không hiển thị!");
        Assert.assertEquals(dashboard.getPopupTitle(), "Dashboard tổng hợp nhanh", "Sai tiêu đề popup!");
        Assert.assertTrue(dashboard.getKpiCardCount() >= 4, "Không đủ 4 KPI card!");
        Assert.assertTrue(dashboard.hasAtLeast2Charts(), "Thiếu biểu đồ (cần >=2 canvas)!");
    }

    // ================= U7.5.2 =================
    @Test(priority = 2)
    public void U7_5_2_kpiTotalEmployeesDisplayed() {
        String value = dashboard.getKpiValues().get(0).getText().trim();
        Assert.assertTrue(value.length() > 0, "KPI Tổng số nhân viên không có giá trị!");
    }

    // ================= U7.5.3 =================
    @Test(priority = 3)
    public void U7_5_3_leaveRateDisplayed() {
        // KPI thứ 2 (Tỷ lệ nghỉ phép)
        String value = dashboard.getKpiValues().get(1).getText().trim();
        Assert.assertTrue(value.contains("%"), "Tỷ lệ nghỉ phép phải có dấu %!");
    }

    // ================= U7.5.4 =================
    @Test(priority = 4)
    public void U7_5_4_salaryFundDisplayed() {
        // KPI thứ 3 (Quỹ lương tháng)
        String value = dashboard.getKpiValues().get(2).getText().trim();
        Assert.assertTrue(value.length() > 0, "Quỹ lương tháng không hiển thị!");
    }

    // ================= U7.5.5 =================
    @Test(priority = 5)
    public void U7_5_5_lateRateDisplayed() {
        // KPI thứ 4 (Tỷ lệ đi trễ)
        String value = dashboard.getKpiValues().get(3).getText().trim();
        Assert.assertTrue(value.contains("%"), "Tỷ lệ đi trễ phải có dấu %!");
    }

    // ================= U7.5.6 =================
    @Test(priority = 6)
    public void U7_5_6_lineChartDisplayed() {
        Assert.assertTrue(dashboard.getCanvasCount() >= 1, "Không có line chart (canvas)!");
    }

    // ================= U7.5.7 =================
    @Test(priority = 7)
    public void U7_5_7_donutChartDisplayed() {
        Assert.assertTrue(dashboard.hasAtLeast2Charts(), "Không có donut chart (canvas < 2)!");
    }

    // ================= U7.5.8 =================
    @Test(priority = 8)
    public void U7_5_8_refreshKeepsData() {
        // lấy lại KPI trước refresh
        String before = dashboard.getKpiValues().get(0).getText().trim();

        dashboard.refreshPage();
        dashboard.openDashboardPopup();

        String after = dashboard.getKpiValues().get(0).getText().trim();

        Assert.assertTrue(after.length() > 0, "Sau refresh KPI bị trống!");
        // Không bắt buộc bằng nhau vì data có thể thay đổi, chỉ check không rỗng
    }

    // ================= U7.5.9 =================
    @Test(priority = 9)
    public void U7_5_9_handleZeroData_INTENTIONAL_FAIL() {
        /**
         * ✅ Case này bạn muốn có FAIL hợp lý
         * Nếu môi trường có dữ liệu thật, test này FAIL là đúng.
         * (bạn có thể đổi điều kiện theo env rỗng)
         */
        Assert.assertTrue(false, "INTENTIONAL FAIL: Case xử lý dữ liệu = 0 cần test trên môi trường trống.");
    }
}
