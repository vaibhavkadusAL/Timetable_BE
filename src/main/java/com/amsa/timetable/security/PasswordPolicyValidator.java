package com.amsa.timetable.security;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

@Component
public class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 10;
    private static final int MAX_LENGTH = 128;

    private static final Pattern UPPER = Pattern.compile("[A-Z]");
    private static final Pattern LOWER = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL = Pattern.compile("[^A-Za-z0-9\\s]");

    private static final Set<String> FORBIDDEN_PASSWORDS = Set.of(
            "admin123", "admin@123", "teacher@123", "password", "password123",
            "password@123", "1234567890", "qwerty1234", "welcome@123", "changeme123"
    );

    /**
     * Validates password strength and blocks known default or weak credentials.
     */
    public void validateOrThrow(String password, String username) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Password must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters.");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Password must not contain whitespace characters.");
        }
        if (!UPPER.matcher(password).find() || !LOWER.matcher(password).find()
                || !DIGIT.matcher(password).find() || !SPECIAL.matcher(password).find()) {
            throw new IllegalArgumentException("Password must include uppercase, lowercase, digit, and special character.");
        }
        String lower = password.toLowerCase();
        if (FORBIDDEN_PASSWORDS.contains(lower)) {
            throw new IllegalArgumentException("Password is too common or matches forbidden default credentials.");
        }
        if (username != null && !username.isBlank() && lower.contains(username.trim().toLowerCase())) {
            throw new IllegalArgumentException("Password must not contain your username.");
        }
    }
}
