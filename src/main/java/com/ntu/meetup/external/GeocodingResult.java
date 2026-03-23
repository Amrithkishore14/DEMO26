package com.ntu.meetup.external;

/**
 * Value object carrying the resolved geographic coordinates for a venue address.
 *
 * <p>Returned by {@link GeocodingService} implementations when a venue string
 * is successfully resolved to a latitude/longitude pair.</p>
 */
public class GeocodingResult {

    private final double latitude;
    private final double longitude;

    /**
     * @param latitude  WGS-84 latitude in decimal degrees
     * @param longitude WGS-84 longitude in decimal degrees
     */
    public GeocodingResult(double latitude, double longitude) {
        this.latitude  = latitude;
        this.longitude = longitude;
    }

    /** @return WGS-84 latitude in decimal degrees */
    public double getLatitude()  { return latitude; }

    /** @return WGS-84 longitude in decimal degrees */
    public double getLongitude() { return longitude; }
}
