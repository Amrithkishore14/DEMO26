package com.ntu.meetup.external;

import java.util.Optional;

/**
 * Contract for weather data providers.
 *
 * <p>Implementations must return {@link Optional#empty()} on any failure
 * rather than propagating exceptions, so that event detail responses degrade
 * gracefully when the weather API is unavailable.</p>
 */
public interface WeatherService {

    /**
     * Fetches current weather at the given coordinates.
     *
     * @param lat latitude in decimal degrees; 0.0 indicates missing coordinates
     * @param lon longitude in decimal degrees; 0.0 indicates missing coordinates
     * @return weather data, or empty if unavailable or coordinates are zero
     */
    Optional<WeatherInfo> fetchCurrentWeather(double lat, double lon);
}
