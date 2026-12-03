package Day12;

import java.time.LocalDate;
import java.util.Objects;

public final class NgoEvent {
    private final int id;
    private final String name;
    private final String location;
    private final LocalDate eventDate;
    private final int capacity;

    public NgoEvent(int id, String name, String location, LocalDate eventDate, int capacity) {
        if (id <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be positive");
        }
        this.id = id;
        this.name = Validation.requireText(name, "Event name");
        this.location = Validation.requireText(location, "Event location");
        this.eventDate = Objects.requireNonNull(eventDate, "Event date must not be null");
        this.capacity = capacity;
    }

    public int getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return String.format(
                "%d. %s | %s | %s | capacity: %d",
                id, name, location, eventDate, capacity);
    }
}
