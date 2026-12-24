package com.qualityflow.android.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.json.JSONException;
import org.json.JSONObject;

public final class CredentialLoader {
    private static final String CREDENTIALS_FILE_ENV = "QUALITYFLOW_CREDENTIALS_FILE";

    private CredentialLoader() {
    }

    public static Credentials load(String key) throws IOException {
        String filePath = System.getenv(CREDENTIALS_FILE_ENV);
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable QUALITYFLOW_CREDENTIALS_FILE is not set.");
        }

        Path source = Path.of(filePath);
        if (!Files.isRegularFile(source)) {
            throw new IllegalStateException(
                    "The configured credential source file does not exist or is not a regular file.");
        }

        JSONObject root;
        try {
            root = new JSONObject(Files.readString(source, StandardCharsets.UTF_8));
        } catch (JSONException exception) {
            throw new IllegalStateException("The configured credential source is malformed JSON.");
        }

        Object entryValue = root.opt(key);
        if (!(entryValue instanceof JSONObject entry)) {
            throw new IllegalStateException("Credential entry is missing: " + key);
        }

        Object usernameValue = entry.opt("username");
        Object passwordValue = entry.opt("password");
        if (!(usernameValue instanceof String username) || username.isBlank()
                || !(passwordValue instanceof String password) || password.isBlank()) {
            throw new IllegalStateException(
                    "Credential entry must contain non-empty username and password fields: " + key);
        }

        return new Credentials(username, password);
    }

    public static final class Credentials {
        private final String username;
        private final String password;

        private Credentials(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String username() {
            return username;
        }

        public String password() {
            return password;
        }
    }
}
