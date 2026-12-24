package com.qualityflow.android.data;

public final class LoginCaseData {
    private final String caseId;
    private final String scenario;
    private final String credentialKey;

    LoginCaseData(String caseId, String scenario, String credentialKey) {
        this.caseId = caseId;
        this.scenario = scenario;
        this.credentialKey = credentialKey;
    }

    public String caseId() {
        return caseId;
    }

    public String scenario() {
        return scenario;
    }

    public String credentialKey() {
        return credentialKey;
    }
}
