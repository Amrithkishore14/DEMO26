package com.ntu.meetup.exception;

/**
 * Thrown when a student lookup by ID or email yields no result in the database.
 * Mapped to HTTP 404 Not Found by {@code StudentNotFoundExceptionMapper}.
 */
public class StudentNotFoundException extends RuntimeException {

    private final String identifier;

    public StudentNotFoundException(String identifier) {
        super("Student with identifier '" + identifier + "' does not exist");
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }
}
