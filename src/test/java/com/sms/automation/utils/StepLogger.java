package com.sms.automation.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class StepLogger {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private StepLogger() {}

    public static void step(String message) {
        System.out.println("[STEP " + LocalTime.now().format(TS) + "] " + message);
    }

    public static void info(String message) {
        System.out.println("[INFO " + LocalTime.now().format(TS) + "] " + message);
    }

    public static void warn(String message) {
        System.out.println("[WARN " + LocalTime.now().format(TS) + "] " + message);
    }
}
