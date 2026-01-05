package com.sms.automation.base;

import com.sms.automation.utils.ScreenshotUtils;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Files;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Base class:
 * - create WebDriver
 * - configure download folder
 * - take screenshot for PASS and FAIL
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws Exception {
        // Ensure folders exist
        Files.createDirectories(TestConfig.downloadDir());
        Files.createDirectories(TestConfig.screenshotDir());

        String browser = TestConfig.browser();
        WebDriver driver;

        if ("chrome".equalsIgnoreCase(browser)) {
            WebDriverManager.chromedriver().setup();

            ChromeOptions options = new ChromeOptions();

            
            // Use Guest profile to avoid using any saved passwords / Google account data
            options.addArguments("--guest");
// IMPORTANT: allow silent printing (useful for PDF export tests)
            // NOTE: Selenium cannot reliably click Chrome's print preview UI.
            // With kiosk-printing + Save-as-PDF sticky settings, Chrome can auto-save.
            options.addArguments("--kiosk-printing");

            // IMPORTANT:
            // Chrome/Google Password Manager may show a "Change your password" dialog
            // if the test account password is detected as compromised.
            // This is a *browser UI* modal (not DOM) and can block Selenium.
            // We disable password manager + leak detection features to keep tests stable.
            options.addArguments("--disable-features=PasswordLeakDetection,PasswordChange,PasswordChangeAssistant,PasswordManagerOnboarding");
            options.addArguments("--no-first-run");
            options.addArguments("--no-default-browser-check");
                        options.addArguments("--disable-sync");
options.addArguments("--disable-notifications");
            // NOTE: Incognito mode can ignore/override download preferences on some Chrome versions.
            // It also makes export/download tests flaky.
            // options.addArguments("--incognito");

            // (Optional) Reduce automation banners (doesn't affect behavior)
            options.setExperimentalOption("excludeSwitches", Arrays.asList("enable-automation"));

            if (TestConfig.headless()) {
                // "--headless=new" is recommended for recent Chrome versions
                options.addArguments("--headless=new");
            }

            // Stability / CI-friendly flags
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");

            // Download config
            Map<String, Object> prefs = new HashMap<>();
            prefs.put("download.default_directory", TestConfig.downloadDir().toAbsolutePath().toString());
            prefs.put("download.prompt_for_download", false);
            prefs.put("download.directory_upgrade", true);
            prefs.put("safebrowsing.enabled", true);
            // Some Chrome builds may block generated files (xlsx) as "potentially unsafe".
            // Disabling download protection helps keep tests deterministic.
            prefs.put("safebrowsing.disable_download_protection", true);
            // Allow multiple file downloads without prompting.
            prefs.put("profile.default_content_setting_values.automatic_downloads", 1);
            prefs.put("profile.default_content_settings.popups", 0);

            // Disable Chrome credential services / password manager prompts
            prefs.put("credentials_enable_service", false);
            prefs.put("profile.password_manager_enabled", false);
                        // Extra: disable leak detection checks
            prefs.put("profile.password_manager_leak_detection", false);
// Block notification prompts (just in case any module requests it)
            prefs.put("profile.default_content_setting_values.notifications", 2);

            // Default print destination: Save as PDF (used with --kiosk-printing)
            String appState = "{"
                    + "\"recentDestinations\":[{\"id\":\"Save as PDF\",\"origin\":\"local\",\"account\":\"\"}],"
                    + "\"selectedDestinationId\":\"Save as PDF\","
                    + "\"version\":2"
                    + "}";
            prefs.put("printing.print_preview_sticky_settings.appState", appState);
            // Avoid opening Chrome PDF viewer
            prefs.put("plugins.always_open_pdf_externally", true);

            options.setExperimentalOption("prefs", prefs);

            driver = new ChromeDriver(options);

            // FORCE: set download behavior via CDP (more reliable than prefs alone)
            // This fixes cases where Excel export downloads to Windows default folder instead of target/downloads.
            try {
                Map<String, Object> params = new HashMap<>();
                params.put("behavior", "allow");
                params.put("downloadPath", TestConfig.downloadDir().toAbsolutePath().toString());
                ((ChromeDriver) driver).executeCdpCommand("Page.setDownloadBehavior", params);
            } catch (Exception e) {
                System.out.println("[WARN] Could not set CDP download behavior: " + e.getMessage());
            }

        } else {
            throw new IllegalArgumentException("Unsupported browser in config.properties: " + browser);
        }

        // Timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));

        DriverManager.setDriver(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        String testName = result.getMethod() != null ? result.getMethod().getMethodName() : "unknown-test";
        String status = result.isSuccess() ? "PASS" : "FAIL";

        try {
            ScreenshotUtils.capture(driver, testName, status);
        } catch (Exception e) {
            System.err.println("[WARN] Cannot capture screenshot: " + e.getMessage());
        }

        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (Exception e) {
            System.err.println("[WARN] Cannot quit driver: " + e.getMessage());
        } finally {
            DriverManager.unload();
        }
    }
}
