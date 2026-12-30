package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;
import com.hcl.training.assignment10.repository.RegistrationRepository;

public final class RegistrationService {
    private final RegistrationValidator validator;
    private final RegistrationRepository repository;
    private final RegistrationNotificationStrategy notificationStrategy;

    public RegistrationService(
            RegistrationValidator validator,
            RegistrationRepository repository,
            RegistrationNotificationStrategy notificationStrategy) {
        this.validator = validator;
        this.repository = repository;
        this.notificationStrategy = notificationStrategy;
    }

    public void register(Registration registration) {
        validator.validate(registration);
        repository.save(registration);
        try {
            notificationStrategy.notifyRegistration(registration);
        } catch (NotificationDeliveryException exception) {
            throw new RegistrationNotificationException(exception);
        }
    }
}
