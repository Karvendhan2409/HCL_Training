package com.hcl.training.assignment10.service;

import com.hcl.training.assignment10.model.Registration;
import com.hcl.training.assignment10.repository.RegistrationRepository;
import java.io.IOException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @Test
    void repositoryFailureDoesNotTriggerNotification() {
        List<String> events = new ArrayList<>();
        IllegalStateException persistenceFailure = new IllegalStateException("storage unavailable");
        RegistrationRepository repository = registration -> {
            events.add("save-attempted");
            throw persistenceFailure;
        };
        RegistrationNotificationStrategy strategy = registration -> events.add("notified");
        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(), repository, strategy);

        assertSame(persistenceFailure, assertThrows(
                IllegalStateException.class,
                () -> service.register(new Registration("Asha", "asha@example.com"))));

        assertEquals(List.of("save-attempted"), events);
    }

    @Test
    void notificationFailureExplicitlyReportsThatRegistrationWasSaved() {
        List<String> events = new ArrayList<>();
        RegistrationRepository repository = registration -> events.add("saved");
        RegistrationNotificationStrategy strategy = registration -> {
            events.add("notification-attempted");
            throw new NotificationDeliveryException(new IOException("provider unavailable"));
        };
        RegistrationService service = new RegistrationService(
                new DefaultRegistrationValidator(), repository, strategy);

        RegistrationNotificationException failure = assertThrows(
                RegistrationNotificationException.class,
                () -> service.register(new Registration("Asha", "asha@example.com")));

        assertEquals(
                "Registration was saved, but its confirmation notification failed.",
                failure.getMessage());
        assertInstanceOf(NotificationDeliveryException.class, failure.getCause());
        assertEquals(List.of("saved", "notification-attempted"), events);
    }
}
