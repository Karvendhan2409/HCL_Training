package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;

public interface RegistrationNotificationStrategy {
    /**
     * Implementations report delivery failures with {@link NotificationDeliveryException}.
     */
    void notifyRegistration(Registration registration);
}
