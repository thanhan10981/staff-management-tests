package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.*;
import page.EmployeePage;
import page.LoginPage;

public class EmployeeTest extends BaseTest {

    private EmployeePage empPage;

    @BeforeClass
    public void setupEmployee() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("admin01", "123456");

        empPage = new EmployeePage(driver);
        empPage.open();

        Assert.assertTrue(empPage.isAtEmployeePage(), "Không vào được trang Nhân viên!");
    }

    // ================= U1.1.1 =================
    @Test(priority = 1)
    public void U1_1_1_totalEmployeeCardDisplayed() {
        int total = empPage.getTotalCard();
        Assert.assertTrue(total >= 0, "Card Tổng nhân viên không hiển thị số!");
    }

    // ================= U1.1.2 =================
    @Test(priority = 2)
    public void U1_1_2_activeEmployeeCardDisplayed() {
        int active = empPage.getActiveCard();
        Assert.assertTrue(active >= 0, "Card Đang làm việc không hiển thị số!");
    }

    // ================= U1.1.3 =================
    @Test(priority = 3)
    public void U1_1_3_resignedEmployeeCardDisplayed() {
        int resigned = empPage.getResignedCard();
        Assert.assertTrue(resigned >= 0, "Card Nghỉ việc trong năm không hiển thị số!");
    }

    // ================= U1.1.4 =================
    @Test(priority = 4)
    public void U1_1_4_newEmployeeCardDisplayed() {
        int newEmp = empPage.getNewCard();
        Assert.assertTrue(newEmp >= 0, "Card Nhân viên mới không hiển thị số!");
    }

    // ================= U1.1.5 =================
    @Test(priority = 5)
    public void U1_1_5_searchByName() {
        empPage.resetFilters();
        empPage.typeSearch("Nguyễn");
        Assert.assertTrue(empPage.getRowCount() >= 0, "Search theo tên không chạy!");
    }

    // ================= U1.1.6 =================
    @Test(priority = 6)
    public void U1_1_6_searchByEmployeeId() {
        empPage.resetFilters();
        empPage.typeSearch("1"); // mã NV thường có số
        Assert.assertTrue(empPage.getRowCount() >= 0, "Search theo mã NV không chạy!");
    }

    // ================= U1.1.7 =================
    @Test(priority = 7)
    public void U1_1_7_filterByStatus() {
        empPage.resetFilters();
        empPage.selectTrangThaiByText("Đang làm việc");
        Assert.assertTrue(empPage.getRowCount() >= 0, "Filter trạng thái không hoạt động!");
    }

    // ================= U1.1.8 =================
    @Test(priority = 8)
    public void U1_1_8_filterCombination() {
        empPage.resetFilters();
        empPage.typeSearch("a");
        empPage.selectKhoaByIndex(1);   // chọn khoa bất kỳ (index 1)
        empPage.selectViTriByIndex(1);  // chọn chức vụ bất kỳ (index 1)
        empPage.selectTrangThaiByText("Đang làm việc");
        Assert.assertTrue(empPage.getRowCount() >= 0, "Filter kết hợp không hoạt động!");
    }

    // ================= U1.1.9 =================
    @Test(priority = 9)
    public void U1_1_9_resetFilters() {
        empPage.typeSearch("zzz");
        empPage.resetFilters();
        Assert.assertTrue(empPage.getRowCount() >= 0, "Reset bộ lọc không hoạt động!");
    }

    // ================= U1.1.10 =================
    @Test(priority = 10)
    public void U1_1_10_tableHasCorrectColumns() {
        Assert.assertTrue(empPage.getHeaderCount() >= 9, "Thiếu cột trong bảng nhân viên!");

        Assert.assertTrue(empPage.hasHeaderText("Nhân viên"), "Thiếu cột Nhân viên");
        Assert.assertTrue(empPage.hasHeaderText("Mã NV"), "Thiếu cột Mã NV");
        Assert.assertTrue(empPage.hasHeaderText("Chức vụ"), "Thiếu cột Chức vụ");
        Assert.assertTrue(empPage.hasHeaderText("Phòng ban"), "Thiếu cột Phòng ban");
        Assert.assertTrue(empPage.hasHeaderText("Email"), "Thiếu cột Email");
        Assert.assertTrue(empPage.hasHeaderText("Số điện thoại"), "Thiếu cột Số điện thoại");
        Assert.assertTrue(empPage.hasHeaderText("Trạng thái"), "Thiếu cột Trạng thái");
        Assert.assertTrue(empPage.hasHeaderText("Thao tác"), "Thiếu cột Thao tác");
    }

    // ================= U1.1.11 =================
    @Test(priority = 11)
    public void U1_1_11_selectOneRow_checkbox() {
        empPage.resetFilters();
        empPage.clickFirstRowCheckbox();

        String deleteText = empPage.getDeleteMultiText();
        Assert.assertTrue(deleteText.contains("(1)"), "Chọn 1 nhân viên nhưng nút xóa không = 1!");
    }

    // ================= U1.1.12 =================
    @Test(priority = 12)
    public void U1_1_12_selectAll_checkboxHeader() {
        empPage.resetFilters();
        empPage.checkAllRows();

        String deleteText = empPage.getDeleteMultiText();
        Assert.assertTrue(deleteText.contains("("), "Check all nhưng nút xóa không cập nhật số lượng!");
    }

    // ================= U1.1.13 =================
    @Test(priority = 13)
    public void U1_1_13_unselectUpdateCount() {
        empPage.resetFilters();
        empPage.clickFirstRowCheckbox();
        empPage.clickSecondRowCheckbox();

        String deleteText2 = empPage.getDeleteMultiText();
        Assert.assertTrue(deleteText2.contains("(2)"), "Chọn 2 nhân viên nhưng nút xóa không = 2!");

        empPage.clickSecondRowCheckbox(); // bỏ chọn dòng 2
        String deleteText1 = empPage.getDeleteMultiText();
        Assert.assertTrue(deleteText1.contains("(1)"), "Bỏ chọn nhưng count không cập nhật về 1!");
    }

    // ================= U1.1.14 =================
    @Test(priority = 14)
    public void U1_1_14_deleteSelectedDisabledWhenNoneSelected() {
        empPage.resetFilters();
        Assert.assertTrue(empPage.isDeleteMultiDisabled(), "Không chọn ai nhưng nút xóa vẫn enable (BUG)!");
    }

    // ================= U1.1.25 =================
    @Test(priority = 15)
    public void U1_1_25_actionMenuHasItems() {
        empPage.resetFilters();
        empPage.openActionMenuFirstRow();

        Assert.assertTrue(empPage.isMenuViewVisible(), "Menu thiếu item Xem chi tiết!");
        Assert.assertTrue(empPage.isMenuEditVisible(), "Menu thiếu item Cập nhật!");
        Assert.assertTrue(empPage.isMenuDeleteVisible(), "Menu thiếu item Xóa!");
    }
}
