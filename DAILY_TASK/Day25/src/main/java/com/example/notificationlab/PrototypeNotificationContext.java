package com.example.notificationlab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.UUID;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped bean: every lookup creates a distinct instance with a new identity hash code.
 * Spring invokes {@code @PostConstruct} on creation, while {@code @PreDestroy} is not managed
 * by the container for prototype beans.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeNotificationContext {
    private final String correlationId = UUID.randomUUID().toString();
    private final LifecycleTracker lifecycleTracker;

    public PrototypeNotificationContext(LifecycleTracker lifecycleTracker) {
        this.lifecycleTracker = lifecycleTracker;
        lifecycleTracker.record("prototypeNotificationContext", "CONSTRUCTOR", this);
    }

    @PostConstruct
    public void onPostConstruct() {
        lifecycleTracker.record("prototypeNotificationContext", "@PostConstruct", this);
    }

    @PreDestroy
    public void onPreDestroy() {
        lifecycleTracker.record("prototypeNotificationContext", "@PreDestroy", this);
    }

    public String correlationId() {
        return correlationId;
    }

    public int identityHashCode() {
        return System.identityHashCode(this);
    }
}
