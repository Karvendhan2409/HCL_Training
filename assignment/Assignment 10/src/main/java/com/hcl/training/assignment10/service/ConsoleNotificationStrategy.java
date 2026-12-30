package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;

import java.util.function.Consumer;

public final class ConsoleNotificationStrategy implements RegistrationNotificationStrategy {
    private final Consumer<String> messageSink;

    public ConsoleNotificationStrategy(Consumer<String> messageSink) {
        this.messageSink = messageSink;
    }

    @Override
    public void notifyRegistration(Registration registration) {
        messageSink.accept("Registration confirmed for " + registration.getEmail());
    }
}
