package com.ntu.meetup.service;

import com.ntu.meetup.cache.EventCacheManager;
import com.ntu.meetup.dao.EventDAO;
import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.exception.UnauthorisedActionException;
import com.ntu.meetup.external.GeocodingResult;
import com.ntu.meetup.external.GeocodingService;
import com.ntu.meetup.external.NominatimGeocodingClient;
import com.ntu.meetup.external.PublicEventService;
import com.ntu.meetup.external.SkiddleEventClient;
import com.ntu.meetup.external.TicketmasterEventClient;
import com.ntu.meetup.model.Event;
import com.ntu.meetup.model.EventStatus;
import com.ntu.meetup.model.EventType;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final EventDAO           eventDAO;
    private final GeocodingService   geocodingClient;
    private final PublicEventService ticketmasterClient;
    private final PublicEventService skiddleClient;
    private final EventCacheManager  cacheManager;

    public EventService() {
        this.eventDAO           = new EventDAO();
        this.geocodingClient    = new NominatimGeocodingClient();
        this.ticketmasterClient = new TicketmasterEventClient();
        this.skiddleClient      = new SkiddleEventClient();
        this.cacheManager       = EventCacheManager.getInstance();
    }

    public Event publishNewEvent(String publisherId, String title, String description,
                                  String type, String date, String venue,
                                  double cost, int maxParticipants) {
        validateEventFields(title, description, type, date, venue, cost, maxParticipants);

        double latitude  = 0.0;
        double longitude = 0.0;

        // try to get coordinates for the venue from Nominatim
        Optional<GeocodingResult> coords = geocodingClient.resolveAddress(venue);
        if (coords.isPresent()) {
            latitude  = coords.get().getLatitude();
            longitude = coords.get().getLongitude();
            log.debug("Venue geocoded: venue='{}', lat={}, lon={}", venue, latitude, longitude);
        } else {
            log.warn("Geocoding returned no result for venue='{}' — coordinates stored as 0.0", venue);
        }

        Event event = new Event();
        event.setEventId(UUID.randomUUID().toString());
        event.setPublisherId(publisherId);
        event.setTitle(title.trim());
        event.setDescription(description.trim());
        event.setType(type.toUpperCase());
        event.setDate(date);
        event.setVenue(venue.trim());
        event.setLatitude(latitude);
        event.setLongitude(longitude);
        event.setCost(cost);
        event.setMaxParticipants(maxParticipants);
        event.setCurrentAttendees(0);
        event.setStatus(EventStatus.OPEN.name());
        event.setCreatedAt(Instant.now().toString());
        event.setSource("internal");

        eventDAO.insertEvent(event);
        cacheManager.invalidateEventCache();

        log.info("Event published: eventId={}, publisherId={}", event.getEventId(), publisherId);
        return event;
    }

    /**
     * Returns whether the event cache currently holds a valid (non-expired) entry.
     * Used by the API layer to set the {@code X-Cache} response header.
     */
    public boolean isCacheValid() {
        return cacheManager.isCacheValid();
    }

    public List<Event> searchEvents(Map<String, String> filters) {
        // Fast path: serve the unfiltered merged list directly from the in-memory cache.
        // This avoids both the MongoDB round-trip and the Ticketmaster HTTP call (~200-500 ms)
        // for the most common request pattern — GET /api/events with no query parameters.
        if (filters.isEmpty() && cacheManager.isCacheValid()) {
            log.debug("Cache HIT — serving {} events from in-memory cache", cacheManager.getCachedEvents().size());
            return cacheManager.getCachedEvents();
        }

        List<Event> internalEvents = eventDAO.findByFilters(filters);
        List<Event> merged = new ArrayList<>(internalEvents);

        // Skiddle is the primary public-event source; Ticketmaster is the fallback
        // used only when Skiddle returns no results (empty list or failure).
        List<Event> publicEvents = Collections.emptyList();
        try {
            publicEvents = skiddleClient.fetchPublicEvents(filters);
            log.debug("Skiddle returned {} public events", publicEvents.size());
        } catch (Exception e) {
            log.warn("Skiddle API call failed during event search: {}", e.getMessage());
        }

        if (publicEvents.isEmpty()) {
            log.debug("Skiddle returned no results — falling back to Ticketmaster");
            try {
                publicEvents = ticketmasterClient.fetchPublicEvents(filters);
                log.debug("Ticketmaster fallback returned {} public events", publicEvents.size());
            } catch (Exception e) {
                log.warn("Ticketmaster fallback API call also failed: {}", e.getMessage());
            }
        }

        merged.addAll(publicEvents);

        // Populate the cache only for unfiltered requests so that subsequent
        // concurrent requests (the thundering-herd scenario) are served in memory.
        if (filters.isEmpty()) {
            cacheManager.updateCache(merged);
            log.debug("Cache MISS — fetched {} events and populated cache", merged.size());
        }

        return merged;
    }

    public Event retrieveEventById(String eventId) {
        return eventDAO.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID " + eventId + " does not exist"));
    }

    public Event modifyEvent(String eventId, String requestorId, Map<String, String> updatedFields) {
        Event existing = retrieveEventById(eventId);
        enforcePublisherOwnership(existing, requestorId);

        Document updates = new Document();

        if (updatedFields.containsKey("title"))       updates.append("title",       updatedFields.get("title").trim());
        if (updatedFields.containsKey("description")) updates.append("description", updatedFields.get("description").trim());
        if (updatedFields.containsKey("type"))        updates.append("type",        updatedFields.get("type").toUpperCase());
        if (updatedFields.containsKey("date"))        updates.append("date",        updatedFields.get("date"));
        if (updatedFields.containsKey("cost"))        updates.append("cost",        Double.parseDouble(updatedFields.get("cost")));
        if (updatedFields.containsKey("maxParticipants")) {
            updates.append("maxParticipants", Integer.parseInt(updatedFields.get("maxParticipants")));
        }

        // re-geocode if venue changed
        if (updatedFields.containsKey("venue")) {
            String newVenue = updatedFields.get("venue").trim();
            updates.append("venue", newVenue);
            geocodingClient.resolveAddress(newVenue).ifPresent(coords -> {
                updates.append("latitude",  coords.getLatitude());
                updates.append("longitude", coords.getLongitude());
            });
        }

        eventDAO.updateEvent(eventId, updates);
        cacheManager.invalidateEventCache();

        return retrieveEventById(eventId);
    }

    public void cancelPublishedEvent(String eventId, String requestorId) {
        Event existing = retrieveEventById(eventId);
        enforcePublisherOwnership(existing, requestorId);
        eventDAO.cancelEvent(eventId);
        cacheManager.invalidateEventCache();
        log.info("Event cancelled: eventId={}, by publisherId={}", eventId, requestorId);
    }

    EventDAO getEventDAO() {
        return eventDAO;
    }

    private void enforcePublisherOwnership(Event event, String requestorId) {
        if (!event.getPublisherId().equals(requestorId)) {
            throw new UnauthorisedActionException(
                    "Only the event publisher may modify or cancel this event");
        }
    }

    private void validateEventFields(String title, String description, String type,
                                     String date, String venue, double cost, int maxParticipants) {
        if (title == null || title.isBlank())             throw new IllegalArgumentException("Title must not be blank");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Description must not be blank");
        if (venue == null || venue.isBlank())             throw new IllegalArgumentException("Venue must not be blank");
        if (maxParticipants <= 0)                         throw new IllegalArgumentException("maxParticipants must be greater than zero");
        if (cost < 0)                                     throw new IllegalArgumentException("Cost must not be negative");

        EventType.fromString(type);

        try {
            Instant eventInstant = Instant.parse(date);
            if (!eventInstant.isAfter(Instant.now())) {
                throw new IllegalArgumentException("Event date must be in the future");
            }
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Date must be a valid ISO 8601 datetime string, e.g. 2026-06-15T18:00:00Z");
        }
    }
}
