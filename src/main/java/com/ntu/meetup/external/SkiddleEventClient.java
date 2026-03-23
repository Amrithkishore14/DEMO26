package com.ntu.meetup.external;

import com.ntu.meetup.model.Event;
import com.ntu.meetup.util.PropertiesLoader;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * External event client backed by the Skiddle Events API v1.
 *
 * <p>Results are mapped to the internal {@link Event} model with
 * {@code source="skiddle"} so the UI can render a "Skiddle" badge.
 * Event IDs are prefixed with {@code "sk_"} to prevent collision with
 * MongoDB-generated UUIDs and Ticketmaster IDs.</p>
 *
 * <h3>Supported filters</h3>
 * <ul>
 *   <li>{@code keyword}       — title keyword search</li>
 *   <li>{@code lat} + {@code lon} — geolocation radius search (15 miles)</li>
 *   <li>{@code type}          — mapped to Skiddle EventCode categories</li>
 * </ul>
 */
public class SkiddleEventClient implements PublicEventService {

    private static final Logger log = LoggerFactory.getLogger(SkiddleEventClient.class);

    private static final String SKIDDLE_ENDPOINT = "https://www.skiddle.com/api/v1/events/search/";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final String     apiKey;
    private final HttpClient httpClient;

    public SkiddleEventClient() {
        this.apiKey     = PropertiesLoader.getOrDefault("skiddle.api.key", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    @Override
    public List<Event> fetchPublicEvents(Map<String, String> filters) {
        if (apiKey.isBlank()) {
            log.debug("Skiddle API key not configured — skipping external event fetch");
            return Collections.emptyList();
        }

        try {
            String url = buildUrl(filters);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("Skiddle API returned HTTP {}", response.statusCode());
                return Collections.emptyList();
            }

            return parseResponse(response.body());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Skiddle API request interrupted");
            return Collections.emptyList();
        } catch (Exception e) {
            log.warn("Skiddle API fetch failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildUrl(Map<String, String> filters) throws Exception {
        StringBuilder url = new StringBuilder(SKIDDLE_ENDPOINT)
                .append("?api_key=").append(apiKey)
                .append("&limit=8")
                .append("&description=1")
                .append("&country=GB");

        String lat = filters.get("lat");
        String lon = filters.get("lon");
        if (lat != null && lon != null && !lat.isBlank() && !lon.isBlank()) {
            url.append("&latitude=").append(lat)
               .append("&longitude=").append(lon)
               .append("&radius=15");
        }

        if (filters.containsKey("keyword") && !filters.get("keyword").isBlank()) {
            url.append("&keyword=")
               .append(URLEncoder.encode(filters.get("keyword"), StandardCharsets.UTF_8));
        }

        String eventCode = resolveEventCode(filters.get("type"));
        if (eventCode != null) {
            url.append("&eventcode=").append(eventCode);
        }

        return url.toString();
    }

    /**
     * Maps internal event types to Skiddle EventCode values.
     * Skiddle codes: LIVE (live music), CLUB (club night), FEST (festival),
     * SPORT (sports), COMEDY, THEATRE, etc.
     */
    private String resolveEventCode(String internalType) {
        if (internalType == null) return null;
        return switch (internalType.toUpperCase()) {
            case "CONCERT"   -> "LIVE";
            case "SPORT"     -> "SPORT";
            case "SOCIAL"    -> "CLUB";
            case "GAMING"    -> "COMEDY";
            default          -> null;
        };
    }

    private List<Event> parseResponse(String responseBody) {
        List<Event> events = new ArrayList<>();

        JSONObject root = new JSONObject(responseBody);
        if (!root.has("results")) return events;

        JSONArray results = root.getJSONArray("results");

        for (int i = 0; i < results.length(); i++) {
            try {
                events.add(mapToEvent(results.getJSONObject(i)));
            } catch (Exception e) {
                log.debug("Skipped malformed Skiddle event: {}", e.getMessage());
            }
        }

        log.debug("Parsed {} events from Skiddle response", events.size());
        return events;
    }

    private Event mapToEvent(JSONObject item) {
        Event event = new Event();

        event.setEventId("sk_" + item.optString("id", "unknown"));
        event.setTitle(item.optString("eventname", "Untitled Event"));
        event.setDescription(item.optString("description", ""));
        event.setSource("skiddle");
        event.setPublisherId("skiddle");
        event.setStatus("OPEN");
        event.setCreatedAt("");
        event.setMaxParticipants(0);
        event.setCurrentAttendees(0);

        // Parse entry price (Skiddle returns it as a string like "5.00" or "Free")
        String priceStr = item.optString("entryprice", "0");
        try {
            event.setCost(Double.parseDouble(priceStr));
        } catch (NumberFormatException e) {
            event.setCost(0.0); // "Free" or empty string
        }

        // Parse date — Skiddle returns "startdate" as "YYYY-MM-DD"
        String startDate = item.optString("startdate", "");
        String startTime = item.optString("starttime", "00:00:00");
        if (!startDate.isBlank()) {
            event.setDate(startDate + "T" + startTime + "Z");
        }

        // Map Skiddle EventCode to internal type
        String eventCode = item.optString("EventCode", "");
        event.setType(resolveInternalType(eventCode));

        // Parse venue details
        if (item.has("venue") && !item.isNull("venue")) {
            JSONObject venue = item.getJSONObject("venue");
            String venueName = venue.optString("name", "");
            String town      = venue.optString("town", "");
            event.setVenue(venueName + (town.isBlank() ? "" : ", " + town));

            try { event.setLatitude(Double.parseDouble(venue.optString("latitude", "0"))); }  catch (Exception ignored) {}
            try { event.setLongitude(Double.parseDouble(venue.optString("longitude", "0"))); } catch (Exception ignored) {}
        }

        if (event.getVenue() == null || event.getVenue().isBlank()) {
            event.setVenue("Unknown Venue");
        }

        return event;
    }

    private String resolveInternalType(String eventCode) {
        return switch (eventCode.toUpperCase()) {
            case "LIVE", "FEST" -> "CONCERT";
            case "SPORT"        -> "SPORT";
            case "CLUB"         -> "SOCIAL";
            default             -> "OTHER";
        };
    }
}
