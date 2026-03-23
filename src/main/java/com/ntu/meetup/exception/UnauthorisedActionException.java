package com.ntu.meetup.exception;

/**
 * Thrown when an authenticated student attempts an action on a resource
 * that belongs to a different student (e.g. updating another student's event).
 * Mapped to HTTP 403 Forbidden by {@code UnauthorisedActionExceptionMapper}.
 */
public class UnauthorisedActionException extends RuntimeException {

    public UnauthorisedActionException(String message) {
        super(message);
    }
}
