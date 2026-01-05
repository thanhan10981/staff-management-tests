package com.sms.automation.utils;

import com.sms.automation.base.TestConfig;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static Path capture(WebDriver driver, String testName, String status) throws Exception {
        if (driver == null) {
            throw new IllegalStateException("driver is null");
        }
        if (!(driver instanceof TakesScreenshot)) {
            throw new IllegalStateException("driver does not support screenshots: " + driver.getClass());
        }

        String timestamp = LocalDateTime.now().format(TS_FMT);
        String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");

        Path dir = TestConfig.screenshotDir().resolve(status);
        FileUtils.forceMkdir(dir.toFile());

        Path out = dir.resolve(timestamp + "_" + safeName + "_" + status + ".png");

        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        FileUtils.copyFile(src, out.toFile());

        System.out.println("[SCREENSHOT] " + status + " -> " + out);
        return out;
    }
}
