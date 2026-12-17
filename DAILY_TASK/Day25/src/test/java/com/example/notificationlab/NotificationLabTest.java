package com.example.notificationlab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@SpringBootTest
class NotificationLabTest {

    @Autowired
    private NotificationDispatcher dispatcher;

    @Autowired
    private ApplicationContext context;

    @Test
    void primaryAndQualifierConstructorInjectionSelectExpectedImplementations() {
        assertInstanceOf(EmailNotificationSender.class, dispatcher.primarySender());
        assertInstanceOf(EmailNotificationSender.class, dispatcher.emailSender());
        assertInstanceOf(SmsNotificationSender.class, dispatcher.smsSender());

        assertSame(dispatcher.emailSender(), dispatcher.primarySender());
        assertNotSame(dispatcher.emailSender(), dispatcher.smsSender());

        assertEquals(
                "[EMAIL] To=donor@ngo.local | Body=Receipt",
                dispatcher.sendViaPrimary("donor@ngo.local", "Receipt"));
        assertEquals(
                "[EMAIL] To=donor@ngo.local | Body=Receipt",
                dispatcher.sendViaEmail("donor@ngo.local", "Receipt"));
        assertEquals(
                "[SMS] To=+91-9876543210 | Body=Alert",
                dispatcher.sendViaSms("+91-9876543210", "Alert"));
    }

    @Test
    void singletonSharesIdentityHashCodeWhilePrototypeCreatesDistinctInstances() {
        SingletonAuditTracker s1 = context.getBean(SingletonAuditTracker.class);
        SingletonAuditTracker s2 = context.getBean(SingletonAuditTracker.class);

        assertSame(s1, s2);
        assertEquals(System.identityHashCode(s1), System.identityHashCode(s2));
        assertEquals(s1.identityHashCode(), s2.identityHashCode());

        PrototypeNotificationContext p1 = context.getBean(PrototypeNotificationContext.class);
        PrototypeNotificationContext p2 = context.getBean(PrototypeNotificationContext.class);

        assertNotSame(p1, p2);
        assertNotEquals(System.identityHashCode(p1), System.identityHashCode(p2));
        assertNotEquals(p1.identityHashCode(), p2.identityHashCode());
        assertNotEquals(p1.correlationId(), p2.correlationId());
    }

    @Test
    void beanLifecycleLogsConstructorPostConstructAndPreDestroyInOrder() {
        LifecycleTracker tracker;
        try (AnnotationConfigApplicationContext isolated =
                new AnnotationConfigApplicationContext(NotificationLabApp.class)) {
            tracker = isolated.getBean(LifecycleTracker.class);
            isolated.getBean(PrototypeNotificationContext.class);

            List<String> beforeClose = tracker.events();
            assertTrue(hasOrderedPhases(beforeClose, "emailSender", "CONSTRUCTOR", "@PostConstruct"));
            assertTrue(hasOrderedPhases(beforeClose, "smsSender", "CONSTRUCTOR", "@PostConstruct"));
            assertTrue(hasOrderedPhases(
                    beforeClose, "notificationDispatcher", "CONSTRUCTOR", "@PostConstruct"));
            assertTrue(hasOrderedPhases(
                    beforeClose, "singletonAuditTracker", "CONSTRUCTOR", "@PostConstruct"));
            assertTrue(hasOrderedPhases(
                    beforeClose, "prototypeNotificationContext", "CONSTRUCTOR", "@PostConstruct"));
        }

        List<String> afterClose = tracker.events();
        assertTrue(hasOrderedPhases(
                afterClose, "emailSender", "CONSTRUCTOR", "@PostConstruct", "@PreDestroy"));
        assertTrue(hasOrderedPhases(
                afterClose, "smsSender", "CONSTRUCTOR", "@PostConstruct", "@PreDestroy"));
        assertTrue(hasOrderedPhases(
                afterClose, "notificationDispatcher", "CONSTRUCTOR", "@PostConstruct", "@PreDestroy"));
        assertTrue(hasOrderedPhases(
                afterClose, "singletonAuditTracker", "CONSTRUCTOR", "@PostConstruct", "@PreDestroy"));
        assertFalse(afterClose.stream()
                .anyMatch(e -> e.startsWith("prototypeNotificationContext | @PreDestroy")));
    }

    private static boolean hasOrderedPhases(
            List<String> events,
            String beanName,
            String... phases) {
        int lastIndex = -1;
        for (String phase : phases) {
            String prefix = beanName + " | " + phase + " |";
            int found = -1;
            for (int i = lastIndex + 1; i < events.size(); i++) {
                if (events.get(i).startsWith(prefix)) {
                    found = i;
                    break;
                }
            }
            if (found == -1) {
                return false;
            }
            lastIndex = found;
        }
        return true;
    }
}
