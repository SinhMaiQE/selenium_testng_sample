package com.crm.automation.data;

import com.crm.automation.core.config.Config;

/** Login credentials. {@link #toString()} masks the password so it never lands in logs or reports. */
public record Credentials(String email, String password) {

    /** Admin account for the current environment (config: user.admin.email / user.admin.password). */
    public static Credentials admin() {
        return new Credentials(Config.get("user.admin.email"), Config.get("user.admin.password"));
    }

    @Override
    public String toString() {
        return email + " / ******";
    }
}
