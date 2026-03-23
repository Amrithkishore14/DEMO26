package com.ntu.meetup.external;

import com.ntu.meetup.util.PropertiesLoader;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

/**
 * Weather client backed by the OpenWeatherMap Current Weather Data API.
 *
 * <p>API key is loaded from application.properties key {@code weather.api.key}.
 * If the key is missing or blank, all calls return empty without attempting
 * any HTTP request.</p>
 *
 * <h3>Coordinate guard</h3>
 * When an event's venue could not be geocoded, both latitude and longitude are
 * stored as {@code 0.0}. This client detects that sentinel value and skips the
 * API call, since OpenWeatherMap would return weather for the Gulf of Guinea
 * (0°N, 0°E) — clearly incorrect.
 *
 * @see <a href="https://openweathermap.org/current">OWM Current Weather API</a>
 */
public class OpenWeatherMapClient implements WeatherService {

    private static final Logger log = LoggerFactory.getLogger(OpenWeatherMapClient.class);

    private static final String OWM_ENDPOINT    = "https://api.openweathermap.org/data/2.5/weather";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    private final String    apiKey;
    private final HttpClient httpClient;

    public OpenWeatherMapClient() {
        this.apiKey     = PropertiesLoader.getOrDefault("weather.api.key", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    /**
     * Fetches current weather conditions at the given coordinates.
     *
     * @param lat latitude — must not be 0.0 (used as sentinel for "not geocoded")
     * @param lon longitude — must not be 0.0
     * @return weather data, or empty on any failure
     */
    @Override
    public Optional<WeatherInfo> fetchCurrentWeather(double lat, double lon) {
        if (lat == 0.0 && lon == 0.0) {
            // Coordinates were never resolved — skip the API call entirely
            return Optional.empty();
        }

        if (apiKey.isBlank()) {
            log.debug("OpenWeatherMap API key not configured — skipping weather fetch");
            return Optional.empty();
        }

        try {
            String url = OWM_ENDPOINT
                    + "?lat=" + lat
                    + "&lon=" + lon
                    + "&appid=" + apiKey
                    + "&units=metric";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("OpenWeatherMap returned HTTP {}: lat={}, lon={}", response.statusCode(), lat, lon);
                return Optional.empty();
            }

            JSONObject body    = new JSONObject(response.body());
            JSONArray  weather = body.getJSONArray("weather");
            JSONObject main    = body.getJSONObject("main");

            String description = weather.getJSONObject(0).getString("description");
            double tempCelsius = main.getDouble("temp");
            int    humidity    = main.getInt("humidity");
            String icon        = weather.getJSONObject(0).getString("icon");

            return Optional.of(new WeatherInfo(description, tempCelsius, humidity, icon));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("OpenWeatherMap request interrupted: lat={}, lon={}", lat, lon);
            return Optional.empty();
        } catch (Exception e) {
            log.warn("OpenWeatherMap fetch failed: lat={}, lon={}: {}", lat, lon, e.getMessage());
            return Optional.empty();
        }
    }
}
