package com.ntu.meetup.exception.mappers;

import com.ntu.meetup.exception.StudentNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Translates {@link StudentNotFoundException} into a 404 Not Found HTTP response.
 */
@Provider
public class StudentNotFoundExceptionMapper implements ExceptionMapper<StudentNotFoundException> {

    @Override
    public Response toResponse(StudentNotFoundException ex) {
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
