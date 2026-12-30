package com.hcl.training.assignment10;

import com.hcl.training.assignment10.model.Registration;
import com.hcl.training.assignment10.repository.InMemoryRegistrationRepository;
import com.hcl.training.assignment10.service.DefaultRegistrationValidator;
import com.hcl.training.assignment10.service.EmailNotificationStrategy;
import com.hcl.training.assignment10.service.RegistrationService;

public final class Assignment10Demo {
    private Assignment10Demo() {
    }

    public static void main(String[] args) {
        InMemoryRegistrationRepository repository = new InMemoryRegistrationRepository();
        EmailNotificationStrategy emailStrategy = new EmailNotificationStrategy(
                (recipient, subject, body) ->
                        System.out.printf("Email to %s: %s - %s%n", recipient, subject, body));

        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(),
                repository,
                emailStrategy);

        service.register(new Registration("Asha", "asha@example.com"));
        System.out.println("Saved registrations: " + repository.findAll().size());
    }
}
