package com.ntu.meetup.model;

/**
 * Enumeration of supported event categories.
 *
 * <p>Using an enum rather than raw String constants gives compile-time safety
 * and makes the type-mapping in {@code TicketmasterEventClient} exhaustive
 * and refactor-safe.</p>
 */
public enum EventType {
    SPORT,
    CONCERT,
    STUDY,
    SOCIETY,
    SIGHTSEEING,
    GAMING,
    OTHER;

    /**
     * Case-insensitive parse with a clear error message, so invalid type
     * strings from request bodies surface as meaningful validation failures
     * rather than generic IllegalArgumentException stack traces.
     *
     * @param value the string to parse
     * @return matching enum constant
     * @throws IllegalArgumentException if the string does not match any constant
     */
    public static EventType fromString(String value) {
        try {
            return EventType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid event type '" + value + "'. " +
                    "Accepted values: SPORT, CONCERT, STUDY, SOCIETY, SIGHTSEEING, GAMING, OTHER");
        }
    }
}
