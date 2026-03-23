package com.ntu.meetup.api;

import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.exception.UnauthorisedActionException;
import com.ntu.meetup.external.OpenWeatherMapClient;
import com.ntu.meetup.external.WeatherInfo;
import com.ntu.meetup.external.WeatherService;
import com.ntu.meetup.filter.Secured;
import com.ntu.meetup.model.Event;
import com.ntu.meetup.service.EventService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Path("/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {

    private static final Logger log = LoggerFactory.getLogger(EventResource.class);

    private final EventService   eventService   = new EventService();
    private final WeatherService weatherService = new OpenWeatherMapClient();

    @POST
    @Secured
    public Response createEvent(String body,
                                @Context ContainerRequestContext requestCtx,
                                @Context UriInfo uriInfo) {
        try {
            String publisherId = (String) requestCtx.getProperty("authenticatedStudentId");
            JSONObject req     = new JSONObject(body);

            String title           = req.optString("title",           "");
            String description     = req.optString("description",     "");
            String type            = req.optString("type",            "");
            String date            = req.optString("date",            "");
            String venue           = req.optString("venue",           "");
            double cost            = req.optDouble("cost",            0.0);
            int    maxParticipants = req.optInt("maxParticipants",    0);

            Event event = eventService.publishNewEvent(publisherId, title, description,
                    type, date, venue, cost, maxParticipants);

            URI location = uriInfo.getBaseUriBuilder()
                    .path("events/{id}")
                    .resolveTemplate("id", event.getEventId())
                    .build();

            return Response.created(location)
                    .entity(event.toJson().toString())
                    .build();

        } catch (IllegalArgumentException e) {
            return badRequestResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error creating event", e);
            return serverErrorResponse("Event creation failed");
        }
    }

    @GET
    public Response listEvents(
            @QueryParam("type")    String type,
            @QueryParam("venue")   String venue,
            @QueryParam("date")    String date,
            @QueryParam("keyword") String keyword,
            @QueryParam("free")    String free) {

        Map<String, String> filters = buildFilterMap(type, venue, date, keyword, free);

        // Capture cache status BEFORE the call so the header accurately reflects
        // whether this response was served from memory or required a fresh fetch.
        boolean cacheHit = filters.isEmpty() && eventService.isCacheValid();

        List<Event> events = eventService.searchEvents(filters);

        long ticketmasterCount = events.stream().filter(e -> "ticketmaster".equals(e.getSource())).count();
        long internalCount     = events.size() - ticketmasterCount;

        JSONArray eventArray = new JSONArray();
        events.forEach(e -> eventArray.put(e.toJson()));

        JSONObject response = new JSONObject()
                .put("source",       ticketmasterCount > 0 ? "internal+ticketmaster" : "internal")
                .put("count",        events.size())
                .put("internal",     internalCount)
                .put("ticketmaster", ticketmasterCount)
                .put("events",       eventArray);

        return Response.ok(response.toString())
                // Cache-Control: let downstream proxies/browsers cache for the same TTL
                .header("Cache-Control", "public, max-age=300")
                // X-Cache: visible in JMeter response headers — HIT proves the cache is working
                .header("X-Cache", cacheHit ? "HIT" : "MISS")
                .build();
    }

    @GET
    @Path("/nearby")
    public Response nearbyEvents(
            @QueryParam("lat") String lat,
            @QueryParam("lon") String lon) {

        Map<String, String> filters = new HashMap<>();
        if (lat != null && !lat.isBlank()) filters.put("lat", lat);
        if (lon != null && !lon.isBlank()) filters.put("lon", lon);

        List<Event> events = eventService.searchEvents(filters);
        List<Event> external = events.stream()
                .filter(e -> "ticketmaster".equals(e.getSource()))
                .toList();

        JSONArray arr = new JSONArray();
        external.forEach(e -> arr.put(e.toJson()));

        JSONObject response = new JSONObject()
                .put("count",  external.size())
                .put("events", arr);

        return Response.ok(response.toString()).build();
    }

    @GET
    @Path("/search")
    public Response searchEvents(
            @QueryParam("type")    String type,
            @QueryParam("venue")   String venue,
            @QueryParam("date")    String date,
            @QueryParam("keyword") String keyword,
            @QueryParam("free")    String free) {
        return listEvents(type, venue, date, keyword, free);
    }

    @GET
    @Path("/{eventId}")
    public Response getEventDetail(@PathParam("eventId") String eventId) {
        try {
            Event event = eventService.retrieveEventById(eventId);
            JSONObject responseBody = event.toJson();

            Optional<WeatherInfo> weather =
                    weatherService.fetchCurrentWeather(event.getLatitude(), event.getLongitude());

            if (weather.isPresent()) {
                WeatherInfo w = weather.get();
                responseBody.put("weather", new JSONObject()
                        .put("description", w.getDescription())
                        .put("tempCelsius",  w.getTempCelsius())
                        .put("humidity",     w.getHumidity())
                        .put("icon",         w.getIcon()));
                responseBody.put("weatherAvailable", true);
            } else {
                responseBody.put("weatherAvailable", false);
            }

            return Response.ok(responseBody.toString()).build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching event detail: eventId={}", eventId, e);
            return serverErrorResponse("Could not retrieve event");
        }
    }

    @PUT
    @Path("/{eventId}")
    @Secured
    public Response updateEvent(
            @PathParam("eventId") String eventId,
            String body,
            @Context ContainerRequestContext requestCtx) {
        try {
            String requestorId = (String) requestCtx.getProperty("authenticatedStudentId");
            JSONObject req     = new JSONObject(body);

            Map<String, String> updates = new HashMap<>();
            if (req.has("title"))           updates.put("title",           req.getString("title"));
            if (req.has("description"))     updates.put("description",     req.getString("description"));
            if (req.has("type"))            updates.put("type",            req.getString("type"));
            if (req.has("date"))            updates.put("date",            req.getString("date"));
            if (req.has("venue"))           updates.put("venue",           req.getString("venue"));
            if (req.has("cost"))            updates.put("cost",            String.valueOf(req.getDouble("cost")));
            if (req.has("maxParticipants")) updates.put("maxParticipants", String.valueOf(req.getInt("maxParticipants")));

            Event updated = eventService.modifyEvent(eventId, requestorId, updates);
            return Response.ok(updated.toJson().toString()).build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (UnauthorisedActionException e) {
            return forbiddenResponse(e.getMessage());
        } catch (IllegalArgumentException e) {
            return badRequestResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error updating event: eventId={}", eventId, e);
            return serverErrorResponse("Event update failed");
        }
    }

    @DELETE
    @Path("/{eventId}")
    @Secured
    public Response cancelEvent(
            @PathParam("eventId") String eventId,
            @Context ContainerRequestContext requestCtx) {
        try {
            String requestorId = (String) requestCtx.getProperty("authenticatedStudentId");
            eventService.cancelPublishedEvent(eventId, requestorId);

            JSONObject body = new JSONObject().put("message", "Event cancelled successfully");
            return Response.ok(body.toString()).build();

        } catch (EventNotFoundException e) {
            return notFoundResponse(e.getMessage());
        } catch (UnauthorisedActionException e) {
            return forbiddenResponse(e.getMessage());
        } catch (Exception e) {
            log.error("Error cancelling event: eventId={}", eventId, e);
            return serverErrorResponse("Event cancellation failed");
        }
    }

    private Map<String, String> buildFilterMap(String type, String venue,
                                               String date, String keyword, String free) {
        Map<String, String> filters = new HashMap<>();
        if (type    != null && !type.isBlank())    filters.put("type",    type);
        if (venue   != null && !venue.isBlank())   filters.put("venue",   venue);
        if (date    != null && !date.isBlank())    filters.put("date",    date);
        if (keyword != null && !keyword.isBlank()) filters.put("keyword", keyword);
        if ("true".equalsIgnoreCase(free))         filters.put("free",    "true");
        return filters;
    }

    private Response badRequestResponse(String message) { return errorResponse(400, "Bad Request", message); }
    private Response notFoundResponse(String message)   { return errorResponse(404, "Not Found", message); }
    private Response forbiddenResponse(String message)  { return errorResponse(403, "Forbidden", message); }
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
