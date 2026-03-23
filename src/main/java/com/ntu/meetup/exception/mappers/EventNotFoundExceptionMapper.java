package com.ntu.meetup.exception.mappers;

import com.ntu.meetup.exception.EventNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Translates {@link EventNotFoundException} into a 404 Not Found HTTP response
 * with the application's standard error JSON envelope.
 */
@Provider
public class EventNotFoundExceptionMapper implements ExceptionMapper<EventNotFoundException> {

    @Override
    public Response toResponse(EventNotFoundException ex) {
        JSONObject body = new JSONObject()
                .put("status",    404)
                .put("error",     "Not Found")
                .put("message",   ex.getMessage())
                .put("timestamp", Instant.now().toString());

        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(body.toString())
                .build();
    }
}
