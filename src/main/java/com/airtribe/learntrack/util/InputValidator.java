package com.airtribe.learntrack.util;

import com.airtribe.learntrack.exception.InvalidInputException;

public final class InputValidator {
    private InputValidator() {}

    public static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(label + " cannot be blank.");
        }
        return value.strip();
    }

    public static String optionalEmail(String email) {
        String value = email == null ? "" : email.strip();
        if (!value.isEmpty() && !value.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) {
            throw new InvalidInputException("Enter a valid email address or leave it blank.");
        }
        return value;
    }

    public static int positive(int value, String label) {
        if (value <= 0) {
            throw new InvalidInputException(label + " must be greater than zero.");
        }
        return value;
    }
}
