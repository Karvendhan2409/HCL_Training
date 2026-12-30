package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;

public final class EmailNotificationStrategy implements RegistrationNotificationStrategy {
    private final EmailGateway emailGateway;

    public EmailNotificationStrategy(EmailGateway emailGateway) {
        this.emailGateway = emailGateway;
    }

    @Override
    public void notifyRegistration(Registration registration) {
        emailGateway.send(
                registration.getEmail(),
                "Registration confirmed",
                "Welcome, " + registration.getName() + ". Your registration is confirmed.");
    }
}
