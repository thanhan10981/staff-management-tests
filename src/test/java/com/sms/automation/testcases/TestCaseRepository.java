package com.sms.automation.testcases;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;

public class TestCaseRepository {

    private static final String DEFAULT_RESOURCE = "SMS_Report_TestCases_updated.xlsx";
    private static final Map<String, TestCaseRow> BY_ID = new HashMap<>();
    private static boolean loaded = false;

    private TestCaseRepository() {}

    public static synchronized void ensureLoaded() {
        if (loaded) return;

        // Priority:
        // 1) System property: testcase.excelPath (absolute/relative path)
        // 2) Classpath resource: SMS_Report_TestCases_updated.xlsx
        String path = System.getProperty("testcase.excelPath");

        try (InputStream is = (path != null && !path.isBlank())
                ? new FileInputStream(path)
                : openResource(DEFAULT_RESOURCE)) {

            if (is == null) {
                System.err.println("[TESTCASE] Cannot find Excel file. " +
                        "Provide -Dtestcase.excelPath=... or put " + DEFAULT_RESOURCE + " on classpath.");
                loaded = true;
                return;
            }

            Workbook wb = new XSSFWorkbook(is);
            Sheet sheet = wb.getSheetAt(0);

            Row header = sheet.getRow(0);
            if (header == null) {
                System.err.println("[TESTCASE] Excel has no header row.");
                loaded = true;
                return;
            }

            Map<String, Integer> col = headerMap(header);

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String testCaseId = cell(row, col.get("Test Case ID"));
                if (isBlank(testCaseId)) continue;

                TestCaseRow t = new TestCaseRow(
                        cell(row, col.get("Scenario ID")),
                        cell(row, col.get("Scenario")),
                        testCaseId.trim(),
                        cell(row, col.get("Test Case Name")),
                        cell(row, col.get("Test Case Description")),
                        cell(row, col.get("Status")),
                        cell(row, col.get("Owner")),
                        cell(row, col.get("Approver(s)")),
                        cell(row, col.get("Comments")),
                        cell(row, col.get("Use Case(s)")),
                        cell(row, col.get("Functional Requirement(s)")),
                        cell(row, col.get("Classification A")),
                        cell(row, col.get("Classification B"))
                );

                BY_ID.put(testCaseId.trim(), t);
            }

            loaded = true;
            System.out.println("[TESTCASE] Loaded " + BY_ID.size() + " test cases from Excel.");
        } catch (Exception e) {
            loaded = true;
            System.err.println("[TESTCASE] Failed to load Excel testcases: " + e.getMessage());
        }
    }

    public static Optional<TestCaseRow> get(String id) {
        ensureLoaded();
        if (id == null) return Optional.empty();
        return Optional.ofNullable(BY_ID.get(id.trim()));
    }

    public static List<TestCaseRow> getMany(List<String> ids) {
        ensureLoaded();
        List<TestCaseRow> out = new ArrayList<>();
        if (ids == null) return out;
        for (String id : ids) {
            if (id == null) continue;
            TestCaseRow row = BY_ID.get(id.trim());
            if (row != null) out.add(row);
        }
        return out;
    }

    private static InputStream openResource(String resourceName) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        InputStream is = cl.getResourceAsStream(resourceName);
        if (is == null) {
            is = TestCaseRepository.class.getClassLoader().getResourceAsStream(resourceName);
        }
        return is;
    }

    private static Map<String, Integer> headerMap(Row header) {
        Map<String, Integer> map = new HashMap<>();
        for (Cell c : header) {
            String name = readCellAsString(c);
            if (!isBlank(name)) {
                map.put(name.trim(), c.getColumnIndex());
            }
        }
        return map;
    }

    private static String cell(Row row, Integer idx) {
        if (idx == null) return "";
        Cell c = row.getCell(idx);
        return readCellAsString(c);
    }

    private static String readCellAsString(Cell c) {
        if (c == null) return "";
        try {
            if (c.getCellType() == CellType.STRING) return c.getStringCellValue();
            if (c.getCellType() == CellType.NUMERIC) {
                double v = c.getNumericCellValue();
                if (Math.floor(v) == v) return String.valueOf((long) v);
                return String.valueOf(v);
            }
            if (c.getCellType() == CellType.BOOLEAN) return String.valueOf(c.getBooleanCellValue());
            if (c.getCellType() == CellType.FORMULA) {
                try {
                    return c.getStringCellValue();
                } catch (Exception ignore) {
                    return String.valueOf(c.getNumericCellValue());
                }
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty() || Objects.equals(s.trim(), "NaN");
    }
}
