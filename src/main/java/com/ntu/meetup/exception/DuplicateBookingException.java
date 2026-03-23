package com.ntu.meetup.exception;

/**
 * Thrown when a student attempts to book an event they have already booked.
 * Mapped to HTTP 409 Conflict by {@code DuplicateBookingExceptionMapper}.
 */
public class DuplicateBookingException extends RuntimeException {

    private final String studentId;
    private final String eventId;

    public DuplicateBookingException(String studentId, String eventId) {
        super("Student " + studentId + " has already booked event " + eventId);
        this.studentId = studentId;
        this.eventId   = eventId;
    }

    /** Convenience constructor used when a descriptive message is more appropriate than IDs. */
    public DuplicateBookingException(String message) {
        super(message);
        this.studentId = null;
        this.eventId   = null;
    }

    public String getStudentId() { return studentId; }
    public String getEventId()   { return eventId; }
}
