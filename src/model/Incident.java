package model;

public record Incident(String id, int priority, long sequence, String locationId) {

    public Incident {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Incident id is required");
        }
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Priority must be 1-5");
        }
        if (locationId == null || locationId.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
    }
}