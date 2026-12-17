package com.example.notificationlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class NotificationLabApp {
    public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(NotificationLabApp.class, args);
        try {
            NotificationDispatcher dispatcher =
                    context.getBean(NotificationDispatcher.class);
            System.out.println("\n=== @Primary & @Qualifier Constructor Injection ===");
            System.out.println("Primary channel: " + dispatcher.primarySender().channel());
            System.out.println(dispatcher.sendViaPrimary("asha@ngo.local", "Welcome!"));
            System.out.println(dispatcher.sendViaEmail("asha@ngo.local", "Receipt #101"));
            System.out.println(dispatcher.sendViaSms("+91-9876543210", "OTP: 482910"));

            SingletonAuditTracker singleton1 = context.getBean(SingletonAuditTracker.class);
            SingletonAuditTracker singleton2 = context.getBean(SingletonAuditTracker.class);

            PrototypeNotificationContext prototype1 =
                    context.getBean(PrototypeNotificationContext.class);
            PrototypeNotificationContext prototype2 =
                    context.getBean(PrototypeNotificationContext.class);

            System.out.println("\n=== Singleton vs Prototype Identity Hash Codes ===");
            System.out.printf("Singleton 1: 0x%08x | Singleton 2: 0x%08x | same=%s%n",
                    singleton1.identityHashCode(),
                    singleton2.identityHashCode(),
                    singleton1 == singleton2);
            System.out.printf("Prototype 1: 0x%08x (%s) | Prototype 2: 0x%08x (%s) | same=%s%n",
                    prototype1.identityHashCode(),
                    prototype1.correlationId(),
                    prototype2.identityHashCode(),
                    prototype2.correlationId(),
                    prototype1 == prototype2);
        } finally {
            context.close();
        }
    }
}
