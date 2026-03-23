package com.ntu.meetup.api;

import com.ntu.meetup.exception.DuplicateBookingException;
import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.filter.Secured;
import com.ntu.meetup.model.Rating;
import com.ntu.meetup.service.RatingService;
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

@Path("/ratings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RatingResource {

    private static final Logger log = LoggerFactory.getLogger(RatingResource.class);

    private final RatingService ratingService = new RatingService();

    // only students who actually attended (have a booking) can submit a rating
    @POST
    @Secured
    public Response submitRating(String body,
                                 @Context ContainerRequestContext requestCtx,
                                 @Context UriInfo uriInfo) {
        try {
            String studentId = (String) requestCtx.getProperty("authenticatedStudentId");
            JSONObject req   = new JSONObject(body);

            String eventId = req.optString("eventId", "").trim();
            int    score   = req.optInt("score",   0);
            String comment = req.optString("comment", "").trim();

            if (eventId.isBlank()) {
                return badRequestResponse("eventId is required");
            }

            Rating rating = ratingService.submitAttendeeRating(studentId, eventId, score, comment);

            URI location = uriInfo.getBaseUriBuilder()
                    .path("ratings/{id}")
                    .resolveTemplate("id", rating.getRatingId())
                    .build();

            return Response.created(location)
                    .entity(rating.toJson().toString())
                    .build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (DuplicateBookingException e) {
            return conflictResponse(e.getMessage());
        } catch (IllegalArgumentException e) {
            return badRequestResponse(e.getMessage());
        } catch (IllegalStateException e) {
            return conflictResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error submitting rating", e);
            return serverErrorResponse("Rating submission failed");
        }
    }

    @GET
    @Path("/event/{eventId}")
    public Response getEventRatings(@PathParam("eventId") String eventId) {
        try {
            List<Rating> ratings      = ratingService.retrieveEventRatings(eventId);
            double       averageScore = ratingService.computeAverageScore(eventId);

            JSONArray ratingArray = new JSONArray();
            ratings.forEach(r -> ratingArray.put(r.toJson()));

            JSONObject response = new JSONObject()
                    .put("eventId",      eventId)
                    .put("averageScore", Math.round(averageScore * 10.0) / 10.0)
                    .put("totalRatings", ratings.size())
                    .put("ratings",      ratingArray);

            return Response.ok(response.toString()).build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error retrieving ratings for eventId={}", eventId, e);
            return serverErrorResponse("Could not retrieve ratings");
        }
    }

    private Response badRequestResponse(String message) { return errorResponse(400, "Bad Request", message); }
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
