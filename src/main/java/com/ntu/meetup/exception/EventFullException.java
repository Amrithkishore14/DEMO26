package com.ntu.meetup.exception;

/**
 * Thrown when a booking attempt fails because the atomic attendee increment
 * in MongoDB returns null — meaning the event has reached its maximum
 * participant capacity.
 *
 * <p>This exception is the correct outcome of the TOCTOU-safe
 * {@code findOneAndUpdate} approach: rather than reading the current count
 * and comparing it separately (which would be vulnerable to a race), we
 * atomically attempt the increment with a conditional filter and surface this
 * exception when the filter does not match.</p>
 *
 * Mapped to HTTP 409 Conflict by {@code EventFullExceptionMapper}.
 */
public class EventFullException extends RuntimeException {

    private final String eventId;

    public EventFullException(String eventId) {
        super("Event " + eventId + " has reached its maximum participant capacity");
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }
}
