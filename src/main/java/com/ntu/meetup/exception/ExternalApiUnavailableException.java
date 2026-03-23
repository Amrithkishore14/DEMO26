package com.ntu.meetup.exception;

/**
 * Thrown internally by external API clients (Ticketmaster, OpenWeatherMap, Nominatim)
 * when a network call fails.
 *
 * <p>This exception is always caught within the service layer and never
 * propagated to the resource layer or the JAX-RS exception mapper chain.
 * External API failures result in graceful degradation (empty results / missing
 * weather) rather than 500 errors visible to the client.</p>
 */
public class ExternalApiUnavailableException extends RuntimeException {

    private final String apiName;

    public ExternalApiUnavailableException(String apiName, String reason, Throwable cause) {
        super("External API '" + apiName + "' is unavailable: " + reason, cause);
        this.apiName = apiName;
    }

    public String getApiName() {
        return apiName;
    }
}
