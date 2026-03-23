package com.ntu.meetup.exception.mappers;

import com.ntu.meetup.exception.UnauthorisedActionException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Translates {@link UnauthorisedActionException} into a 403 Forbidden HTTP response.
 */
@Provider
public class UnauthorisedActionExceptionMapper implements ExceptionMapper<UnauthorisedActionException> {

    @Override
    public Response toResponse(UnauthorisedActionException ex) {
        JSONObject body = new JSONObject()
                .put("status",    403)
                .put("error",     "Forbidden")
                .put("message",   ex.getMessage())
                .put("timestamp", Instant.now().toString());

        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(body.toString())
                .build();
    }
}
