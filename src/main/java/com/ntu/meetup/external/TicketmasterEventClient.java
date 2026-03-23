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
 * External event client backed by the Ticketmaster Discovery API v2.
 *
 * <p>Results are mapped to the internal {@link Event} model with
 * {@code source="ticketmaster"} so the UI can render a "Ticketmaster" badge.
 * Event IDs are prefixed with {@code "tm_"} to prevent collision with
 * MongoDB-generated UUIDs.</p>
 *
 * <h3>Supported filters</h3>
 * <ul>
 *   <li>{@code keyword} — title/description keyword search</li>
 *   <li>{@code type}    — mapped to Ticketmaster classificationName</li>
 *   <li>{@code lat} + {@code lon} — radius search (10 miles) for nearby events</li>
 * </ul>
 */
public class TicketmasterEventClient implements PublicEventService {

    private static final Logger log = LoggerFactory.getLogger(TicketmasterEventClient.class);

    private static final String TM_ENDPOINT    = "https://app.ticketmaster.com/discovery/v2/events.json";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final String     apiKey;
    private final HttpClient httpClient;

    public TicketmasterEventClient() {
        this.apiKey     = PropertiesLoader.getOrDefault("ticketmaster.api.key", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    @Override
    public List<Event> fetchPublicEvents(Map<String, String> filters) {
        if (apiKey.isBlank()) {
            log.debug("Ticketmaster API key not configured — skipping external event fetch");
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
                log.warn("Ticketmaster API returned HTTP {}", response.statusCode());
                return Collections.emptyList();
            }

            return parseResponse(response.body());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Ticketmaster API request interrupted");
            return Collections.emptyList();
        } catch (Exception e) {
            log.warn("Ticketmaster API fetch failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildUrl(Map<String, String> filters) throws Exception {
        StringBuilder url = new StringBuilder(TM_ENDPOINT)
                .append("?apikey=").append(apiKey)
                .append("&size=8")
                .append("&countryCode=GB");

        String lat = filters.get("lat");
        String lon = filters.get("lon");
        if (lat != null && lon != null && !lat.isBlank() && !lon.isBlank()) {
            url.append("&latlong=").append(lat).append(",").append(lon)
               .append("&radius=15&unit=miles");
        }

        if (filters.containsKey("keyword") && !filters.get("keyword").isBlank()) {
            url.append("&keyword=")
               .append(URLEncoder.encode(filters.get("keyword"), StandardCharsets.UTF_8));
        }

        String classification = resolveClassification(filters.get("type"));
        if (classification != null) {
            url.append("&classificationName=")
               .append(URLEncoder.encode(classification, StandardCharsets.UTF_8));
        }

        return url.toString();
    }

    private String resolveClassification(String internalType) {
        if (internalType == null) return null;
        return switch (internalType.toUpperCase()) {
            case "CONCERT" -> "Music";
            case "SPORT"   -> "Sports";
            case "GAMING"  -> "Arts & Theatre";
            default        -> null;
        };
    }

    private List<Event> parseResponse(String responseBody) {
        List<Event> events = new ArrayList<>();

        JSONObject root = new JSONObject(responseBody);
        if (!root.has("_embedded")) return events;

        JSONObject embedded = root.getJSONObject("_embedded");
        if (!embedded.has("events")) return events;

        JSONArray results = embedded.getJSONArray("events");

        for (int i = 0; i < results.length(); i++) {
            try {
                events.add(mapToEvent(results.getJSONObject(i)));
            } catch (Exception e) {
                log.debug("Skipped malformed Ticketmaster event: {}", e.getMessage());
            }
        }

        log.debug("Parsed {} events from Ticketmaster response", events.size());
        return events;
    }

    private Event mapToEvent(JSONObject item) {
        Event event = new Event();

        event.setEventId("tm_" + item.optString("id", "unknown"));
        event.setTitle(item.optString("name", "Untitled Event"));
        event.setDescription(item.optString("info", item.optString("pleaseNote", "")));
        event.setSource("ticketmaster");
        event.setPublisherId("ticketmaster");
        event.setType("OTHER");
        event.setStatus("OPEN");
        event.setCreatedAt("");
        event.setMaxParticipants(0);
        event.setCurrentAttendees(0);
        event.setCost(0.0);

        // Parse date
        if (item.has("dates") && !item.isNull("dates")) {
            JSONObject dates = item.getJSONObject("dates");
            if (dates.has("start") && !dates.isNull("start")) {
                JSONObject start = dates.getJSONObject("start");
                String localDate = start.optString("localDate", "");
                String localTime = start.optString("localTime", "00:00:00");
                if (!localDate.isBlank()) {
                    event.setDate(localDate + "T" + localTime + "Z");
                }
            }
        }

        // Parse price
        if (item.has("priceRanges") && !item.isNull("priceRanges")) {
            JSONArray prices = item.getJSONArray("priceRanges");
            if (prices.length() > 0) {
                event.setCost(prices.getJSONObject(0).optDouble("min", 0.0));
            }
        }

        // Parse venue from nested _embedded
        if (item.has("_embedded") && !item.isNull("_embedded")) {
            JSONObject emb = item.getJSONObject("_embedded");
            if (emb.has("venues") && !emb.isNull("venues")) {
                JSONArray venues = emb.getJSONArray("venues");
                if (venues.length() > 0) {
                    JSONObject venue = venues.getJSONObject(0);
                    String venueName = venue.optString("name", "");
                    String city = "";
                    if (venue.has("city") && !venue.isNull("city")) {
                        city = venue.getJSONObject("city").optString("name", "");
                    }
                    event.setVenue(venueName + (city.isBlank() ? "" : ", " + city));

                    if (venue.has("location") && !venue.isNull("location")) {
                        JSONObject loc = venue.getJSONObject("location");
                        try { event.setLatitude(Double.parseDouble(loc.optString("latitude", "0"))); } catch (Exception ignored) {}
                        try { event.setLongitude(Double.parseDouble(loc.optString("longitude", "0"))); } catch (Exception ignored) {}
                    }
                }
            }
        }

        if (event.getVenue() == null || event.getVenue().isBlank()) {
            event.setVenue("Unknown Venue");
        }

        // Map classification to internal type
        if (item.has("classifications") && !item.isNull("classifications")) {
            JSONArray classifications = item.getJSONArray("classifications");
            if (classifications.length() > 0) {
                JSONObject cls = classifications.getJSONObject(0);
                if (cls.has("segment") && !cls.isNull("segment")) {
                    String segment = cls.getJSONObject("segment").optString("name", "");
                    if ("Music".equalsIgnoreCase(segment)) event.setType("CONCERT");
                    else if ("Sports".equalsIgnoreCase(segment)) event.setType("SPORT");
                }
            }
        }

        return event;
    }
}
