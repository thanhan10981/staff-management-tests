package com.sms.automation.base;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads test configuration from src/test/resources/config.properties
 * and allows overrides via JVM system properties (-Dkey=value).
 */
public class TestConfig {

    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = TestConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException("Cannot find " + CONFIG_FILE + " on classpath");
            }
            PROPS.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + CONFIG_FILE, e);
        }
    }

    private static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }

    public static String baseUrl() {
        return get("app.baseUrl");
    }

    public static String username() {
        return get("app.username");
    }

    public static String password() {
        return get("app.password");
    }

    public static String browser() {
        return get("browser");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static long timeoutSeconds() {
        return Long.parseLong(get("timeout.seconds"));
    }

    public static Path downloadDir() {
        return Paths.get(get("download.dir")).toAbsolutePath();
    }

    public static Path screenshotDir() {
        return Paths.get(get("screenshot.dir")).toAbsolutePath();
    }
}
