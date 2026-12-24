package com.qualityflow.android.data;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public final class LoginCaseDataLoader {
    private static final Path DATA_FILE = Path.of("data", "login-cases.csv");
    private static final Set<String> REQUIRED_HEADERS =
            Set.of("case_id", "scenario", "credential_key");

    private LoginCaseDataLoader() {
    }

    public static LoginCaseData load(String caseId) throws IOException {
        try (Reader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .get()
                     .parse(reader)) {
            Map<String, Integer> headers = parser.getHeaderMap();
            if (headers == null || !headers.keySet().containsAll(REQUIRED_HEADERS)) {
                throw new IllegalStateException("Login CSV is missing one or more required columns.");
            }

            Set<String> seenIds = new HashSet<>();
            LoginCaseData match = null;
            for (CSVRecord record : parser) {
                if (!record.isConsistent()) {
                    throw new IllegalStateException("Login CSV contains a row with an invalid column count.");
                }

                String rowId = record.get("case_id");
                String scenario = record.get("scenario");
                String credentialKey = record.get("credential_key");
                if (rowId.isBlank() || scenario.isBlank() || credentialKey.isBlank()) {
                    throw new IllegalStateException("Login CSV contains a blank required value.");
                }
                if (!seenIds.add(rowId)) {
                    throw new IllegalStateException("Login CSV contains a duplicate case ID: " + rowId);
                }
                if (rowId.equals(caseId)) {
                    match = new LoginCaseData(rowId, scenario, credentialKey);
                }
            }

            if (match == null) {
                throw new IllegalStateException("Login CSV does not contain the requested case ID: " + caseId);
            }
            return match;
        }
    }
}
