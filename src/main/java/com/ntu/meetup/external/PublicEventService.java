package com.ntu.meetup.external;

import com.ntu.meetup.model.Event;

import java.util.List;
import java.util.Map;

/**
 * Contract for external public-event data providers.
 *
 * <p>Implementations must return an empty list on any failure — never propagate
 * external API errors to the caller. The caller (EventService) merges the result
 * with internal MongoDB events; an empty list simply means "no external events
 * this time", which is a valid and expected degraded state.</p>
 */
public interface PublicEventService {

    /**
     * Fetches public events from an external source matching the given filters.
     *
     * @param filters optional query parameters (type, keyword, venue, etc.)
     * @return list of external events mapped to the internal {@link Event} model,
     *         or empty list on failure
     */
    List<Event> fetchPublicEvents(Map<String, String> filters);
}
