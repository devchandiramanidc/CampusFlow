package com.sms.util;

import com.sms.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Utility class providing validation routines for Student Management data.
 */
public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{7,20}$");

    public static void requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
    }

    public static void validateEmail(String email) {
        requireNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }

    public static void validatePhone(String phone) {
        if (phone != null && !phone.trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
                throw new ValidationException("Invalid phone number format: " + phone);
            }
        }
    }

    public static void validateCredits(int credits) {
        if (credits <= 0 || credits > 10) {
            throw new ValidationException("Course credits must be between 1 and 10.");
        }
    }

    public static void validateCapacity(int capacity) {
        if (capacity <= 0 || capacity > 500) {
            throw new ValidationException("Course capacity must be between 1 and 500.");
        }
    }

    public static void validateMarks(double assignment, double midterm, double finalExam) {
        if (assignment < 0.0 || assignment > 20.0) {
            throw new ValidationException("Assignment marks must be between 0 and 20.");
        }
        if (midterm < 0.0 || midterm > 30.0) {
            throw new ValidationException("Midterm marks must be between 0 and 30.");
        }
        if (finalExam < 0.0 || finalExam > 50.0) {
            throw new ValidationException("Final exam marks must be between 0 and 50.");
        }
    }
}
