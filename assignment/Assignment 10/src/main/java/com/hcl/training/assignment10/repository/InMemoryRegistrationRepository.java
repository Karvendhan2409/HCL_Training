package com.hcl.training.assignment10.repository;

import com.hcl.training.assignment10.model.Registration;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class InMemoryRegistrationRepository implements RegistrationRepository {
    private final Map<String, Registration> registrations = new LinkedHashMap<>();

    @Override
    public void save(Registration registration) {
        String key = registration.getEmail().toLowerCase(Locale.ROOT);
        if (registrations.putIfAbsent(key, registration) != null) {
            throw new IllegalStateException("A registration already exists for this email");
        }
    }

    public Map<String, Registration> findAll() {
        return Collections.unmodifiableMap(registrations);
    }
}
