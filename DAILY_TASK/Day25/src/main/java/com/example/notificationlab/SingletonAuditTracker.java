package com.example.notificationlab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Default singleton-scoped bean: every lookup returns the same instance and identity hash code.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class SingletonAuditTracker {
    private final LifecycleTracker lifecycleTracker;

    public SingletonAuditTracker(LifecycleTracker lifecycleTracker) {
        this.lifecycleTracker = lifecycleTracker;
        lifecycleTracker.record("singletonAuditTracker", "CONSTRUCTOR", this);
    }

    @PostConstruct
    public void onPostConstruct() {
        lifecycleTracker.record("singletonAuditTracker", "@PostConstruct", this);
    }

    @PreDestroy
    public void onPreDestroy() {
        lifecycleTracker.record("singletonAuditTracker", "@PreDestroy", this);
    }

    public int identityHashCode() {
        return System.identityHashCode(this);
    }
}
