package com.ntu.meetup.filter;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.ntu.meetup.util.MongoConnectionManager;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.bson.Document;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Date;

@Provider
@Secured
public class AuthenticationFilter implements ContainerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);
    private static final String BEARER_PREFIX      = "Bearer ";
    private static final String AUTH_HEADER        = "Authorization";
    private static final String STUDENT_ID_CONTEXT = "authenticatedStudentId";

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String authHeader = requestContext.getHeaderString(AUTH_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            abortWithUnauthorised(requestContext, "Missing or malformed Authorization header. " +
                    "Expected: Authorization: Bearer <token>");
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isBlank()) {
            abortWithUnauthorised(requestContext, "Bearer token is empty");
            return;
        }

        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        MongoCollection<Document> sessions = db.getCollection("sessions");
        MongoCollection<Document> students = db.getCollection("students");

        Document session = sessions.find(
                Filters.and(
                        Filters.eq("token", token),
                        Filters.gt("expiresAt", Date.from(Instant.now()))))
                .first();

        if (session == null) {
            log.debug("Token validation failed — token not found or expired");
            abortWithUnauthorised(requestContext, "Session token is invalid or has expired");
            return;
        }

        String studentId = session.getString("studentId");

        // make sure the student account still exists
        Document studentDoc = students.find(Filters.eq("studentId", studentId)).first();
        if (studentDoc == null) {
            log.warn("Session token references deleted student: studentId={}", studentId);
            abortWithUnauthorised(requestContext, "Account associated with this session no longer exists");
            return;
        }

        requestContext.setProperty(STUDENT_ID_CONTEXT, studentId);
        log.debug("Token validated successfully for studentId={}", studentId);
    }

    private void abortWithUnauthorised(ContainerRequestContext ctx, String message) {
        JSONObject body = new JSONObject()
                .put("status",    401)
                .put("error",     "Unauthorized")
                .put("message",   message)
                .put("timestamp", Instant.now().toString());

        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .type(MediaType.APPLICATION_JSON)
                .entity(body.toString())
                .build());
    }
}
