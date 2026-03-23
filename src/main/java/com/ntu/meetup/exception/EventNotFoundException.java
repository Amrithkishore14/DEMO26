package com.ntu.meetup.exception;

/**
 * Thrown when an event lookup by ID yields no result in the database.
 * Mapped to HTTP 404 Not Found by {@code EventNotFoundExceptionMapper}.
 */
public class EventNotFoundException extends RuntimeException {

    private final String eventId;

    public EventNotFoundException(String eventId) {
        super("Event with ID " + eventId + " does not exist");
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }
}
