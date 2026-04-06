package com.placementcell.validation;

import com.placementcell.exception.InvalidPhoneNumberException;
import com.placementcell.exception.ValidationException;

import java.time.LocalDate;
import java.util.Set;
import java.util.regex.Pattern;

public abstract class AbstractValidator<T> implements Validator<T> {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    protected String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    protected void validateEmail(String email, String fieldName) throws ValidationException {
        String clean = requireText(email, fieldName);
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("Enter a valid email address.");
        }
    }

    protected void validatePhoneNumber(String phoneNumber) throws ValidationException {
        String clean = requireText(phoneNumber, "Phone number")
                .replace(" ", "")
                .replace("-", "");

        if (clean.startsWith("+91")) {
            clean = clean.substring(3);
        }

        if (!clean.matches("^[6-9]\\d{9}$")) {
            throw new InvalidPhoneNumberException("Phone number must be a valid 10-digit Indian mobile number.");
        }
    }

    protected void validateRange(double value, double min, double max, String fieldName) throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
        }
    }

    protected void validateNonNegative(int value, String fieldName) throws ValidationException {
        if (value < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
    }

    protected void validatePositive(double value, String fieldName) throws ValidationException {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
    }

    protected void validatePositive(int value, String fieldName) throws ValidationException {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
    }

    protected void validateInSet(String value, String fieldName, Set<String> allowedValues) throws ValidationException {
        String clean = requireText(value, fieldName).toUpperCase();
        if (!allowedValues.contains(clean)) {
            throw new ValidationException(fieldName + " has an invalid value.");
        }
    }

    protected void validateDriveDate(LocalDate date) throws ValidationException {
        if (date == null) {
            throw new ValidationException("Drive date is required.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Drive date cannot be in the past.");
        }
    }
}
