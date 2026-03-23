package com.ntu.meetup.api;

import com.ntu.meetup.exception.StudentNotFoundException;
import com.ntu.meetup.filter.Secured;
import com.ntu.meetup.model.Student;
import com.ntu.meetup.service.StudentService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;
import org.bson.Document;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Instant;

@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {

    private static final Logger log = LoggerFactory.getLogger(StudentResource.class);

    private final StudentService studentService = new StudentService();

    @POST
    @Path("/register")
    public Response registerStudent(String body, @Context UriInfo uriInfo) {
        try {
            JSONObject req = new JSONObject(body);
            String name     = req.optString("name",     "").trim();
            String email    = req.optString("email",    "").trim();
            String password = req.optString("password", "");

            Student student = studentService.registerStudent(name, email, password);

            URI location = uriInfo.getBaseUriBuilder()
                    .path("students/{id}")
                    .resolveTemplate("id", student.getStudentId())
                    .build();

            return Response.created(location)
                    .entity(student.toJson().toString())
                    .build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("EMAIL_CONFLICT:")) {
                return conflictResponse("An account with this email already exists");
            }
            if (e instanceof IllegalArgumentException) {
                return badRequestResponse(e.getMessage());
            }
            log.error("Unexpected error during registration", e);
            return serverErrorResponse("Registration failed due to an internal error");
        }
    }

    @POST
    @Path("/login")
    public Response loginStudent(String body) {
        try {
            JSONObject req  = new JSONObject(body);
            String email    = req.optString("email",    "").trim();
            String password = req.optString("password", "");

            Document session = studentService.authenticateAndCreateSession(email, password);

            JSONObject responseBody = new JSONObject()
                    .put("token",     session.getString("token"))
                    .put("studentId", session.getString("studentId"))
                    .put("name",      session.getString("name"))
                    .put("isAdmin",   session.getBoolean("isAdmin", false));

            return Response.ok(responseBody.toString()).build();

        } catch (StudentNotFoundException | IllegalArgumentException e) {
            return unauthorisedResponse("Invalid email or password");
        } catch (Exception e) {
            log.error("Unexpected error during login", e);
            return serverErrorResponse("Login failed due to an internal error");
        }
    }

    @GET
    @Path("/{studentId}")
    @Secured
    public Response getStudentProfile(
            @PathParam("studentId") String studentId,
            @Context ContainerRequestContext requestCtx) {
        try {
            Student student = studentService.fetchStudentProfile(studentId);
            return Response.ok(student.toJson().toString()).build();
        } catch (StudentNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching student profile: studentId={}", studentId, e);
            return serverErrorResponse("Could not retrieve student profile");
        }
    }

    private Response badRequestResponse(String message)   { return errorResponse(400, "Bad Request", message); }
    private Response unauthorisedResponse(String message) { return errorResponse(401, "Unauthorized", message); }
    private Response notFoundResponse(String message)     { return errorResponse(404, "Not Found", message); }
    private Response conflictResponse(String message)     { return errorResponse(409, "Conflict", message); }
    private Response serverErrorResponse(String message)  { return errorResponse(500, "Internal Server Error", message); }

    private Response errorResponse(int status, String error, String message) {
        JSONObject body = new JSONObject()
                .put("status",    status)
                .put("error",     error)
                .put("message",   message)
                .put("timestamp", Instant.now().toString());
        return Response.status(status).entity(body.toString()).build();
    }
}
