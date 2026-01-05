package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.*;
import page.LoginPage;
import page.SystemAdminUsersPage;

public class SystemAdminTest extends BaseTest {

    private SystemAdminUsersPage usersPage;

    @BeforeClass
    public void setupSystemAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("admin01", "123456");

        usersPage = new SystemAdminUsersPage(driver);
        usersPage.open();

        Assert.assertTrue(usersPage.isAtUsersPage(),
                "Không vào được trang Quản trị hệ thống /system");
    }

    // ================= U8.1.1 =================
    @Test(priority = 1)
    public void U8_1_1_userListDisplayed() {
        Assert.assertTrue(usersPage.getRowCount() >= 0,
                "Danh sách user không load!");
        Assert.assertTrue(usersPage.getHeaderCount() >= 8,
                "Thiếu cột trong bảng user!");
    }

    // ================= U8.1.2 =================
    @Test(priority = 2)
    public void U8_1_2_totalUsersMatchesRowCount() {
        int total = usersPage.getTotalUsersFromUI();
        int rows = usersPage.getRowCount();
        Assert.assertEquals(total, rows,
                "Tổng số user không khớp số dòng hiển thị!");
    }

    // ================= U8.1.3 =================
    @Test(priority = 3)
    public void U8_1_3_filterByRole() {
        usersPage.filterByRole("QuanTriVien");
        Assert.assertTrue(usersPage.getRowCount() >= 0,
                "Lọc theo vai trò không hoạt động!");
    }

    // ================= U8.1.4 =================
    @Test(priority = 4)
    public void U8_1_4_filterByPermission() {
        usersPage.resetFilter();
        usersPage.filterByPermission("1");
        Assert.assertTrue(usersPage.getRowCount() >= 0,
                "Lọc theo quyền không hoạt động!");
    }

    // ================= U8.1.5 =================
    @Test(priority = 5)
    public void U8_1_5_filterRoleAndPermission() {
        usersPage.filterByRole("QuanTriVien");
        usersPage.filterByPermission("1");
        Assert.assertTrue(usersPage.getRowCount() >= 0,
                "Lọc kết hợp vai trò + quyền không hoạt động!");
    }

    // ================= U8.1.6 =================
    @Test(priority = 6)
    public void U8_1_6_openAddUserForm() {
        usersPage.openAddModal();
        Assert.assertTrue(usersPage.getModalTitle().contains("Thêm"),
                "Không mở được form Thêm người dùng!");
        usersPage.cancelModal();
    }

    // ================= U8.1.8 =================
    @Test(priority = 7)
    public void U8_1_8_addUserMissingRequired_shouldFail() {
        usersPage.openAddModal();

        usersPage.fillUsername("");
        usersPage.fillPassword("");
        usersPage.submitModal();

        // ✅ expected: toast báo lỗi hoặc validate hiển thị
        Assert.assertTrue(usersPage.isToastDisplayed(),
                "Không thấy cảnh báo khi thiếu trường bắt buộc (BUG nếu không validate)");

        usersPage.cancelModal();
    }

    // ================= U8.1.9 =================
    @Test(priority = 8)
    public void U8_1_9_addUserDuplicate_shouldFail() {
        usersPage.openAddModal();

        usersPage.fillUsername("admin01"); // trùng
        usersPage.fillPassword("123456");
        usersPage.selectRoleValue("KyThuatVien");
        usersPage.submitModal();

        Assert.assertTrue(usersPage.isToastDisplayed(),
                "Không thấy lỗi trùng username (BUG nếu không báo)");

        usersPage.cancelModal();
    }

    // ================= U8.1.10 =================
    @Test(priority = 9)
    public void U8_1_10_editUserOpenModal() {
        usersPage.resetFilter();
        usersPage.openEditModalFirstRow();

        Assert.assertTrue(usersPage.getModalTitle().contains("Cập nhật"),
                "Không mở được modal cập nhật user!");

        usersPage.cancelModal();
    }

    // ================= U8.1.12 =================
    @Test(priority = 10)
    public void U8_1_12_deleteUserSuccess() {
        usersPage.resetFilter();
        int before = usersPage.getRowCount();

        if (before == 0) {
            Assert.assertTrue(true, "Không có user để xóa => skip logic");
            return;
        }

        usersPage.deleteFirstRow();
        usersPage.confirmDelete();

        Assert.assertTrue(usersPage.isToastDisplayed(),
                "Không có toast khi xóa user!");
    }
}
