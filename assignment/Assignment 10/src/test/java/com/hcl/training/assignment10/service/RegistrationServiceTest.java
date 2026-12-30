package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;
import com.hcl.training.assignment10.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistrationServiceTest {
    @Test
    void validRegistrationIsSavedAndNotified() {
        List<String> events = new ArrayList<>();
        RegistrationRepository repository =
                registration -> events.add("saved:" + registration.getEmail());
        RegistrationNotificationStrategy strategy =
                registration -> events.add("notified:" + registration.getEmail());
        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(), repository, strategy);

        service.register(new Registration("Asha", "asha@example.com"));

        assertEquals(List.of("saved:asha@example.com", "notified:asha@example.com"), events);
    }

    @Test
    void invalidRegistrationDoesNotReachRepositoryOrNotifier() {
        List<String> events = new ArrayList<>();
        RegistrationRepository repository = registration -> events.add("saved");
        RegistrationNotificationStrategy strategy = registration -> events.add("notified");
        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(), repository, strategy);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.register(new Registration("Asha", "not-an-email")));

        assertEquals(List.of(), events);
    }

    @Test
    void notificationStrategyCanBeReplacedWithoutChangingService() {
        List<String> messages = new ArrayList<>();
        RegistrationNotificationStrategy strategy = new ConsoleNotificationStrategy(messages::add);
        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(),
                registration -> { },
                strategy);

        service.register(new Registration("Asha", "asha@example.com"));

        assertEquals(List.of("Registration confirmed for asha@example.com"), messages);
    }
}
