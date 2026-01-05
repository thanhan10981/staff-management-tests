package com.sms.automation.testcases;

import java.util.Objects;

public class TestCaseRow {
    public final String scenarioId;
    public final String scenario;
    public final String testCaseId;
    public final String testCaseName;
    public final String testCaseDescription;
    public final String status;
    public final String owner;
    public final String approvers;
    public final String comments;
    public final String useCases;
    public final String functionalRequirements;
    public final String classificationA;
    public final String classificationB;

    public TestCaseRow(
            String scenarioId,
            String scenario,
            String testCaseId,
            String testCaseName,
            String testCaseDescription,
            String status,
            String owner,
            String approvers,
            String comments,
            String useCases,
            String functionalRequirements,
            String classificationA,
            String classificationB
    ) {
        this.scenarioId = scenarioId;
        this.scenario = scenario;
        this.testCaseId = testCaseId;
        this.testCaseName = testCaseName;
        this.testCaseDescription = testCaseDescription;
        this.status = status;
        this.owner = owner;
        this.approvers = approvers;
        this.comments = comments;
        this.useCases = useCases;
        this.functionalRequirements = functionalRequirements;
        this.classificationA = classificationA;
        this.classificationB = classificationB;
    }

    public String shortSummary() {
        return String.format("%s | %s | %s", safe(testCaseId), safe(testCaseName), safe(scenario));
    }

    public String pretty() {
        StringBuilder sb = new StringBuilder();
        sb.append("Scenario ID: ").append(safe(scenarioId)).append("\n");
        sb.append("Scenario   : ").append(safe(scenario)).append("\n");
        sb.append("TestCase ID: ").append(safe(testCaseId)).append("\n");
        sb.append("Name       : ").append(safe(testCaseName)).append("\n");
        sb.append("Status     : ").append(safe(status)).append("\n");
        sb.append("Owner      : ").append(safe(owner)).append("\n");
        sb.append("Approvers  : ").append(safe(approvers)).append("\n");
        sb.append("Class A    : ").append(safe(classificationA)).append("\n");
        sb.append("Class B    : ").append(safe(classificationB)).append("\n");
        if (!isBlank(useCases)) sb.append("Use Cases  : ").append(safe(useCases)).append("\n");
        if (!isBlank(functionalRequirements)) sb.append("FRs        : ").append(safe(functionalRequirements)).append("\n");
        if (!isBlank(comments)) sb.append("Comments   : ").append(safe(comments)).append("\n");
        if (!isBlank(testCaseDescription)) {
            sb.append("Description:\n").append(testCaseDescription.trim()).append("\n");
        }
        return sb.toString();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty() || Objects.equals(s.trim(), "NaN");
    }

    private static String safe(String s) {
        return isBlank(s) ? "" : s.trim();
    }
}
