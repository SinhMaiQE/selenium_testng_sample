package com.crm.automation.data;

import com.crm.automation.core.data.JsonDataReader;

import java.util.List;

/** Typed access to testdata/login.json. Add a case by adding a JSON row, no Java change needed. */
public final class LoginData {

    private static final String FILE = "testdata/login.json";

    private record Content(List<LoginCase> invalidLogins, List<LoginCase> maliciousInputs) {
    }

    private static volatile Content content;

    private LoginData() {
    }

    public static List<LoginCase> invalidLogins() {
        return content().invalidLogins();
    }

    public static List<LoginCase> maliciousInputs() {
        return content().maliciousInputs();
    }

    private static Content content() {
        if (content == null) {
            synchronized (LoginData.class) {
                if (content == null) {
                    content = JsonDataReader.read(FILE, Content.class);
                }
            }
        }
        return content;
    }
}
