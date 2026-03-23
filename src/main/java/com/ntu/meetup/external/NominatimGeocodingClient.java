package com.ntu.meetup.external;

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
import java.util.Optional;

/**
 * Geocoding client backed by the Nominatim OpenStreetMap API.
 *
 * <p>Nominatim is a free, open-source geocoder with no API key requirement,
 * making it appropriate for student projects. The usage policy requires a
 * descriptive User-Agent header, which this client always sends.</p>
 *
 * <h3>Graceful degradation</h3>
 * Any HTTP error, parse failure, or network timeout returns
 * {@link Optional#empty()}. The caller stores coordinates as 0.0 and the
 * weather widget on the event detail page is silently suppressed.
 *
 * @see <a href="https://nominatim.org/release-docs/latest/api/Search/">Nominatim Search API</a>
 */
public class NominatimGeocodingClient implements GeocodingService {

    private static final Logger log = LoggerFactory.getLogger(NominatimGeocodingClient.class);

    private static final String NOMINATIM_ENDPOINT = "https://nominatim.openstreetmap.org/search";
    private static final String USER_AGENT         = "NTU-MeetUp-App/1.0 (academic-project)";
    private static final Duration REQUEST_TIMEOUT  = Duration.ofSeconds(5);

    private final HttpClient httpClient;

    public NominatimGeocodingClient() {
        // A single HttpClient instance is reused across calls (connection pooling)
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    /**
     * Resolves a venue address string to geographic coordinates via Nominatim.
     *
     * <p>Only the first result is used (limit=1). If Nominatim returns an empty
     * array, or if the HTTP response is non-200, {@link Optional#empty()} is returned
     * and a warning is logged.</p>
     *
     * @param address the venue address to geocode
     * @return resolved coordinates, or empty on any failure
     */
    @Override
    public Optional<GeocodingResult> resolveAddress(String address) {
        if (address == null || address.isBlank()) {
            return Optional.empty();
        }

        try {
            String encodedQuery = URLEncoder.encode(address, StandardCharsets.UTF_8);
            String url = NOMINATIM_ENDPOINT + "?q=" + encodedQuery + "&format=json&limit=1";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    // Nominatim usage policy requires a User-Agent identifying the application
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("Nominatim returned HTTP {}: address='{}'", response.statusCode(), address);
                return Optional.empty();
            }

            JSONArray results = new JSONArray(response.body());
            if (results.isEmpty()) {
                log.warn("Nominatim returned no results for address='{}'", address);
                return Optional.empty();
            }

            JSONObject first = results.getJSONObject(0);
            double latitude  = Double.parseDouble(first.getString("lat"));
            double longitude = Double.parseDouble(first.getString("lon"));

            log.debug("Address resolved: '{}' → ({}, {})", address, latitude, longitude);
            return Optional.of(new GeocodingResult(latitude, longitude));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Nominatim request interrupted for address='{}'", address);
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Nominatim geocoding failed for address='{}': {}", address, e.getMessage());
            return Optional.empty();
        }
    }
}
