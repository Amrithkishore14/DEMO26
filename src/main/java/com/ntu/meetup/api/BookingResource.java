package com.ntu.meetup.api;

import com.ntu.meetup.exception.DuplicateBookingException;
import com.ntu.meetup.exception.EventFullException;
import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.exception.UnauthorisedActionException;
import com.ntu.meetup.filter.Secured;
import com.ntu.meetup.model.Booking;
import com.ntu.meetup.service.BookingService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Secured
public class BookingResource {

    private static final Logger log = LoggerFactory.getLogger(BookingResource.class);

    private final BookingService bookingService = new BookingService();

    @POST
    public Response bookEvent(String body,
                              @Context ContainerRequestContext requestCtx,
                              @Context UriInfo uriInfo) {
        try {
            String studentId = (String) requestCtx.getProperty("authenticatedStudentId");
            JSONObject req   = new JSONObject(body);
            String eventId   = req.optString("eventId", "").trim();

            if (eventId.isBlank()) {
                return badRequestResponse("eventId is required");
            }

            Booking booking = bookingService.registerAttendee(studentId, eventId);

            URI location = uriInfo.getBaseUriBuilder()
                    .path("bookings/{id}")
                    .resolveTemplate("id", booking.getBookingId())
                    .build();

            return Response.created(location)
                    .entity(booking.toJson().toString())
                    .build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (DuplicateBookingException e) {
            return conflictResponse(e.getMessage());
        } catch (EventFullException e) {
            return conflictResponse(e.getMessage());
        } catch (IllegalStateException e) {
            return conflictResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error creating booking", e);
            return serverErrorResponse("Booking failed due to an internal error");
        }
    }

    @GET
    @Path("/student/{studentId}")
    public Response getStudentBookings(
            @PathParam("studentId") String studentId,
            @Context ContainerRequestContext requestCtx) {
        try {
            String authenticatedId = (String) requestCtx.getProperty("authenticatedStudentId");

            if (!studentId.equals(authenticatedId)) {
                return forbiddenResponse("You may only view your own bookings");
            }

            List<Booking> bookings = bookingService.retrieveStudentBookings(studentId);

            JSONArray bookingArray = new JSONArray();
            bookings.forEach(b -> bookingArray.put(b.toJson()));

            JSONObject response = new JSONObject()
                    .put("count",    bookings.size())
                    .put("bookings", bookingArray);

            return Response.ok(response.toString()).build();

        } catch (Exception e) {
            log.error("Error retrieving bookings for studentId={}", studentId, e);
            return serverErrorResponse("Could not retrieve bookings");
        }
    }

    @DELETE
    @Path("/{bookingId}")
    public Response cancelBooking(
            @PathParam("bookingId") String bookingId,
            @Context ContainerRequestContext requestCtx) {
        try {
            String authenticatedId = (String) requestCtx.getProperty("authenticatedStudentId");
            bookingService.cancelAttendeeBooking(bookingId, authenticatedId);

            JSONObject body = new JSONObject().put("message", "Booking cancelled successfully");
            return Response.ok(body.toString()).build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (UnauthorisedActionException e) {
            return forbiddenResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error cancelling booking: bookingId={}", bookingId, e);
            return serverErrorResponse("Booking cancellation failed");
        }
    }

    private Response badRequestResponse(String message) { return errorResponse(400, "Bad Request", message); }
    private Response forbiddenResponse(String message)  { return errorResponse(403, "Forbidden", message); }
    private Response notFoundResponse(String message)   { return errorResponse(404, "Not Found", message); }
    private Response conflictResponse(String message)   { return errorResponse(409, "Conflict", message); }
    private Response serverErrorResponse(String message){ return errorResponse(500, "Internal Server Error", message); }

    private Response errorResponse(int status, String error, String message) {
        JSONObject body = new JSONObject()
                .put("status",    status)
                .put("error",     error)
                .put("message",   message)
                .put("timestamp", Instant.now().toString());
        return Response.status(status).entity(body.toString()).build();
    }
}
