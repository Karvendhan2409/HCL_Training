package com.hcl.training.assignment10.service;

public final class RegistrationNotificationException extends RuntimeException {
    public RegistrationNotificationException(Throwable cause) {
        super("Registration was saved, but its confirmation notification failed.", cause);
    }
}
