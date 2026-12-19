package com.codereview.auth;

import java.util.regex.Pattern;

public final class PasswordPolicy {

    public static final String MESSAGE =
            "Password must be 8 to 72 characters and include one letter, one number and one special character.";

    private static final Pattern PATTERN =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,72}$");

    private PasswordPolicy() {
    }

    public static boolean isValid(String password) {
        return password != null && PATTERN.matcher(password).matches();
    }
}