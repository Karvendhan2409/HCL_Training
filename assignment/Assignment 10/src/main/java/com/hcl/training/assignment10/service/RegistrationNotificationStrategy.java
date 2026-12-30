package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;

public interface RegistrationNotificationStrategy {
    void notifyRegistration(Registration registration);
}
