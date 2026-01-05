package com.sms.automation.listeners;

import com.sms.automation.testcases.TestCaseRepository;
import com.sms.automation.testcases.TestCaseRow;
import org.testng.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Console listener that prints:
 *  - which Excel Test Case(s) are being executed (mapped via @Test(description="TC-ID"))
 *  - the corresponding Test Case content from the Excel file in src/test/resources
 *
 * Mapping rule:
 *  - Put the Excel "Test Case ID" into @Test(description="...").
 *  - You can map multiple IDs using comma/semicolon, e.g. @Test(description="RPT-001;RPT-004")
 */
public class TestCaseConsoleListener implements IInvokedMethodListener, ITestListener {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        if (!method.isTestMethod()) return;

        String methodName = testResult.getMethod().getQualifiedName();
        String desc = testResult.getMethod().getDescription();

        System.out.println();
        System.out.println("============================================================");
        System.out.println("[TEST START] " + LocalDateTime.now().format(TS) + " | " + methodName);

        List<String> ids = parseIds(desc);
        if (!ids.isEmpty()) {
            System.out.println("[MAPPING] Excel Test Case ID(s): " + String.join(", ", ids));
            TestCaseRepository.ensureLoaded();
            List<TestCaseRow> rows = TestCaseRepository.getMany(ids);

            if (!rows.isEmpty()) {
                for (TestCaseRow r : rows) {
                    System.out.println("------------------------------------------------------------");
                    System.out.print(r.pretty());
                }
            } else {
                System.out.println("[MAPPING] Not found in Excel. Check the Test Case ID in @Test(description).");
            }
        } else {
            System.out.println("[MAPPING] (none) -> Add @Test(description=\"RPT-001\") to map with Excel.");
        }

        System.out.println("============================================================");
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        // no-op
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[TEST PASS] " + result.getMethod().getQualifiedName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[TEST FAIL] " + result.getMethod().getQualifiedName());
        Throwable t = result.getThrowable();
        if (t != null) {
            System.out.println("[ERROR] " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[TEST SKIP] " + result.getMethod().getQualifiedName());
    }

    @Override public void onStart(ITestContext context) { /* no-op */ }
    @Override public void onFinish(ITestContext context) { /* no-op */ }
    @Override public void onTestStart(ITestResult result) { /* no-op */ }
    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult result) { /* no-op */ }
    @Override public void onTestFailedWithTimeout(ITestResult result) { onTestFailure(result); }

    private static List<String> parseIds(String desc) {
        if (desc == null) return Collections.emptyList();
        String cleaned = desc.trim();
        if (cleaned.isEmpty()) return Collections.emptyList();

        // allow: "RPT-001" or "RPT-001,RPT-004" or "RPT-001; RPT-004"
        String[] parts = cleaned.split("[,;|\n]");
        return Arrays.stream(parts)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
