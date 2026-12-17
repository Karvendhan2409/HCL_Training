package com.example.notificationlab;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Records bean lifecycle callbacks in chronological order and logs each event.
 */
@Component
public class LifecycleTracker {
    private static final Logger log = LoggerFactory.getLogger(LifecycleTracker.class);
    private final List<String> events = new CopyOnWriteArrayList<>();

    public void record(String beanName, String phase, Object instance) {
        int identityHash = System.identityHashCode(instance);
        String entry = "%s | %s | idHash=0x%08x".formatted(beanName, phase, identityHash);
        events.add(entry);
        log.info("[LIFECYCLE] {}", entry);
    }

    public List<String> events() {
        return List.copyOf(events);
    }
}
