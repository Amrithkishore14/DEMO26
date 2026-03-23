package com.ntu.meetup.model;

/**
 * Lifecycle states of an event.
 *
 * <p>Events are never hard-deleted from the database. CANCELLED is a soft-delete
 * state that preserves booking history and allows the publisher to explain
 * cancellation to attendees.</p>
 */
public enum EventStatus {
    /** Event is accepting bookings. */
    OPEN,
    /** Event has reached its {@code maxParticipants} capacity. */
    FULL,
    /** Publisher has cancelled the event. No further bookings permitted. */
    CANCELLED
}
