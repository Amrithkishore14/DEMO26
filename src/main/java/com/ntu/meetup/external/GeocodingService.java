package com.ntu.meetup.external;

import java.util.Optional;

/**
 * Contract for geocoding services that resolve human-readable addresses to
 * geographic coordinates.
 *
 * <p>Implementations must handle HTTP errors and timeouts gracefully, returning
 * {@link Optional#empty()} rather than propagating exceptions. Event creation
 * must not be blocked by geocoding failures.</p>
 */
public interface GeocodingService {

    /**
     * Attempts to resolve the given address string to a latitude/longitude pair.
     *
     * @param address the human-readable venue address to geocode
     * @return {@link Optional} containing coordinates if resolved, or empty on
     *         failure (ambiguous result, no match, or API unavailable)
     */
    Optional<GeocodingResult> resolveAddress(String address);
}
