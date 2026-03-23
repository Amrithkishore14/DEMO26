package com.ntu.meetup.exception.mappers;

import com.ntu.meetup.exception.EventFullException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Translates {@link EventFullException} into a 409 Conflict HTTP response.
 */
@Provider
public class EventFullExceptionMapper implements ExceptionMapper<EventFullException> {

    @Override
    public Response toResponse(EventFullException ex) {
        JSONObject body = new JSONObject()
                .put("status",    409)
                .put("error",     "Conflict")
                .put("message",   ex.getMessage())
                .put("timestamp", Instant.now().toString());

        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(body.toString())
                .build();
    }
}
