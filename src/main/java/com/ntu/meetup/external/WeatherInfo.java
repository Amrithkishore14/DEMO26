package com.ntu.meetup.external;

/**
 * Value object representing current weather conditions at a specific location.
 *
 * <p>Populated by {@link WeatherService} implementations from the OpenWeatherMap API
 * response and attached to event detail responses when coordinates are available.</p>
 */
public class WeatherInfo {

    private final String description;
    private final double tempCelsius;
    private final int    humidity;
    private final String icon;

    /**
     * @param description human-readable weather condition (e.g. "light rain")
     * @param tempCelsius current temperature in degrees Celsius
     * @param humidity    relative humidity percentage
     * @param icon        OpenWeatherMap icon code (e.g. "10d") for client-side icon rendering
     */
    public WeatherInfo(String description, double tempCelsius, int humidity, String icon) {
        this.description = description;
        this.tempCelsius = tempCelsius;
        this.humidity    = humidity;
        this.icon        = icon;
    }

    public String getDescription() { return description; }
    public double getTempCelsius() { return tempCelsius; }
    public int    getHumidity()    { return humidity; }
    public String getIcon()        { return icon; }
}
