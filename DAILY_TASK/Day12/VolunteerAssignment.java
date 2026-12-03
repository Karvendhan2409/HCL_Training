package Day12;

import java.math.BigDecimal;
import java.util.Objects;

public final class VolunteerAssignment {
    private final int id;
    private final Volunteer volunteer;
    private final NgoEvent event;
    private final String role;
    private final BigDecimal hours;

    public VolunteerAssignment(
            int id, Volunteer volunteer, NgoEvent event, String role, BigDecimal hours) {
        if (id <= 0) {
            throw new IllegalArgumentException("Assignment ID must be positive");
        }
        this.volunteer = Objects.requireNonNull(volunteer, "Volunteer must not be null");
        this.event = Objects.requireNonNull(event, "Event must not be null");
        this.role = Validation.requireText(role, "Volunteer role");
        this.hours = Objects.requireNonNull(hours, "Planned hours must not be null");
        if (hours.signum() <= 0) {
            throw new IllegalArgumentException("Planned hours must be positive");
        }
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public NgoEvent getEvent() {
        return event;
    }

    @Override
    public String toString() {
        return String.format(
                "#%d | %s | %s | %s hours",
                id, volunteer.getName(), event, hours.toPlainString());
    }
}
