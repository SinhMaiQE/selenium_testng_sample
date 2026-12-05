package com.crm.automation.data;

/** One row of data-driven login test data (testdata/login.json). */
public record LoginCase(String name, String email, String password, Expectation expected) {

    public enum Expectation {
        /** Server rejects the credentials and shows an error alert. */
        ERROR_MESSAGE,
        /** Form is not submitted / user stays on the login page (e.g. required-field validation). */
        STAY_ON_LOGIN_PAGE
    }

    /** Shown as the parameter name in TestNG/Allure; deliberately omits the password. */
    @Override
    public String toString() {
        return name;
    }
}
