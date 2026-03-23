package com.ntu.meetup.api;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.ntu.meetup.filter.Secured;
import com.ntu.meetup.model.EventType;
import com.ntu.meetup.util.MongoConnectionManager;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Secured
public class AdminResource {

    private static final Logger log = LoggerFactory.getLogger(AdminResource.class);

    // hard delete any event and all its bookings — admin only
    @DELETE
    @Path("/events/{eventId}")
    public Response deleteEvent(
            @PathParam("eventId") String eventId,
            @Context ContainerRequestContext requestCtx) {

        Response adminCheck = requireAdmin(requestCtx);
        if (adminCheck != null) return adminCheck;

        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        MongoCollection<Document> events   = db.getCollection("events");
        MongoCollection<Document> bookings = db.getCollection("bookings");

        Document event = events.find(Filters.eq("eventId", eventId)).first();
        if (event == null) {
            return errorResponse(404, "Not Found", "Event not found: " + eventId);
        }

        long bookingsDeleted = bookings.deleteMany(Filters.eq("eventId", eventId)).getDeletedCount();
        events.deleteOne(Filters.eq("eventId", eventId));

        log.info("Admin deleted eventId={} along with {} booking(s)", eventId, bookingsDeleted);

        JSONObject body = new JSONObject()
                .put("message",         "Event deleted successfully")
                .put("eventId",         eventId)
                .put("bookingsDeleted", bookingsDeleted);
        return Response.ok(body.toString()).build();
    }

    @GET
    @Path("/users")
    public Response getAllUsers(@Context ContainerRequestContext requestCtx) {
        Response adminCheck = requireAdmin(requestCtx);
        if (adminCheck != null) return adminCheck;

        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        MongoCollection<Document> students = db.getCollection("students");
        MongoCollection<Document> bookings = db.getCollection("bookings");

        JSONArray usersArr = new JSONArray();
        students.find().forEach(doc -> {
            String studentId  = doc.getString("studentId");
            long bookingCount = bookings.countDocuments(Filters.eq("studentId", studentId));

            JSONObject user = new JSONObject()
                    .put("studentId",    studentId)
                    .put("name",         doc.getString("name"))
                    .put("email",        doc.getString("email"))
                    .put("registeredAt", doc.getString("registeredAt"))
                    .put("isAdmin",      Boolean.TRUE.equals(doc.getBoolean("isAdmin")))
                    .put("bookingCount", bookingCount);
            usersArr.put(user);
        });

        JSONObject body = new JSONObject()
                .put("users", usersArr)
                .put("total", usersArr.length());
        return Response.ok(body.toString()).build();
    }

    @GET
    @Path("/analytics")
    public Response getAnalytics(@Context ContainerRequestContext requestCtx) {
        Response adminCheck = requireAdmin(requestCtx);
        if (adminCheck != null) return adminCheck;

        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        MongoCollection<Document> events   = db.getCollection("events");
        MongoCollection<Document> bookings = db.getCollection("bookings");
        MongoCollection<Document> students = db.getCollection("students");

        long totalEvents   = events.countDocuments();
        long totalBookings = bookings.countDocuments();
        long totalStudents = students.countDocuments();

        JSONObject byType = new JSONObject();
        for (EventType type : EventType.values()) {
            long count = events.countDocuments(Filters.eq("type", type.name()));
            byType.put(type.name(), count);
        }

        List<Bson> topPipeline = Arrays.asList(
                Aggregates.group("$eventId", Accumulators.sum("count", 1)),
                Aggregates.sort(Sorts.descending("count")),
                Aggregates.limit(3)
        );

        JSONArray topEvents = new JSONArray();
        bookings.aggregate(topPipeline).forEach(doc -> {
            String eventId     = doc.getString("_id");
            int    bookingsCnt = doc.getInteger("count", 0);

            Document eventDoc = events.find(Filters.eq("eventId", eventId)).first();
            String title = (eventDoc != null) ? eventDoc.getString("title") : eventId;

            topEvents.put(new JSONObject()
                    .put("eventId",      eventId)
                    .put("title",        title)
                    .put("bookingCount", bookingsCnt));
        });

        JSONObject body = new JSONObject()
                .put("totalEvents",   totalEvents)
                .put("totalBookings", totalBookings)
                .put("totalStudents", totalStudents)
                .put("eventsByType",  byType)
                .put("topEvents",     topEvents);

        return Response.ok(body.toString()).build();
    }

    // check that the authenticated student is actually an admin
    private Response requireAdmin(ContainerRequestContext requestCtx) {
        String studentId = (String) requestCtx.getProperty("authenticatedStudentId");
        if (studentId == null) {
            return errorResponse(401, "Unauthorized", "Authentication required");
        }

        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        Document student = db.getCollection("students")
                .find(Filters.eq("studentId", studentId))
                .first();

        if (student == null || !Boolean.TRUE.equals(student.getBoolean("isAdmin"))) {
            log.warn("Non-admin access attempt to admin endpoint by studentId={}", studentId);
            return errorResponse(403, "Forbidden", "Admin access required");
        }
        return null;
    }

    private Response errorResponse(int status, String error, String message) {
        JSONObject body = new JSONObject()
                .put("status",    status)
                .put("error",     error)
                .put("message",   message)
                .put("timestamp", Instant.now().toString());
        return Response.status(status).entity(body.toString()).build();
    }
}
