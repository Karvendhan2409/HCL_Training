package com.hcl.training.assignment10.model;

public final class Registration {
    private final String name;
    private final String email;

    public Registration(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
