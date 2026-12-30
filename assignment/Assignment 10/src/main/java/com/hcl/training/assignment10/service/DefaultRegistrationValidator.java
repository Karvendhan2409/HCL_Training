package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;

import java.util.regex.Pattern;

public final class DefaultRegistrationValidator implements RegistrationValidator {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    public void validate(Registration registration) {
        if (registration == null) {
            throw new IllegalArgumentException("Registration is required");
        }
        if (registration.getName() == null || registration.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (registration.getEmail() == null
                || !EMAIL_PATTERN.matcher(registration.getEmail()).matches()) {
            throw new IllegalArgumentException("A valid email address is required");
        }
    }
}
