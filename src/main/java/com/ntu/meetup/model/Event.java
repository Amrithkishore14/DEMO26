package com.ntu.meetup.model;

import org.bson.Document;
import org.json.JSONObject;

/**
 * POJO representing a student-created or externally-sourced meet-up event.
 *
 * <p>Events created through the application REST API are persisted in MongoDB.
 * Events fetched from the Ticketmaster public API are mapped to this same model
 * and merged into search results at the service layer, with their {@code source}
 * field set to {@code "ticketmaster"} to distinguish them from internal records.</p>
 *
 * <p>Latitude and longitude are resolved at creation time via the Nominatim
 * geocoding service. If geocoding fails, both default to {@code 0.0} rather
 * than blocking event creation — the weather widget silently degrades in that
 * case, as documented in {@code OpenWeatherMapClient}.</p>
 */
public class Event {

    private String      eventId;
    private String      publisherId;
    private String      title;
    private String      description;
    private String      type;
    private String      date;
    private String      venue;
    private double      latitude;
    private double      longitude;
    private double      cost;
    private int         maxParticipants;
    private int         currentAttendees;
    private String      status;
    private String      createdAt;
    /** Distinguishes internal events ("internal") from Ticketmaster events ("ticketmaster"). */
    private String      source = "internal";

    public Event() {}

    // -------------------------------------------------------------------------
    // MongoDB document conversion
    // -------------------------------------------------------------------------

    /**
     * Converts this event to a MongoDB {@link Document} for insertion.
     *
     * @return document representation suitable for the {@code events} collection
     */
    public Document toDocument() {
        return new Document()
                .append("eventId",          eventId)
                .append("publisherId",      publisherId)
                .append("title",            title)
                .append("description",      description)
                .append("type",             type)
                .append("date",             date)
                .append("venue",            venue)
                .append("latitude",         latitude)
                .append("longitude",        longitude)
                .append("cost",             cost)
                .append("maxParticipants",  maxParticipants)
                .append("currentAttendees", currentAttendees)
                .append("status",           status)
                .append("createdAt",        createdAt)
                .append("source",           source);
    }

    /**
     * Reconstructs an {@link Event} from a MongoDB document.
     *
     * @param doc document from the {@code events} collection
     * @return populated {@link Event}
     */
    public static Event fromDocument(Document doc) {
        Event e = new Event();
        e.eventId          = doc.getString("eventId");
        e.publisherId      = doc.getString("publisherId");
        e.title            = doc.getString("title");
        e.description      = doc.getString("description");
        e.type             = doc.getString("type");
        e.date             = doc.getString("date");
        e.venue            = doc.getString("venue");
        e.latitude         = doc.getDouble("latitude")  != null ? doc.getDouble("latitude")  : 0.0;
        e.longitude        = doc.getDouble("longitude") != null ? doc.getDouble("longitude") : 0.0;
        e.cost             = doc.getDouble("cost")      != null ? doc.getDouble("cost")      : 0.0;
        e.maxParticipants  = doc.getInteger("maxParticipants",  0);
        e.currentAttendees = doc.getInteger("currentAttendees", 0);
        e.status           = doc.getString("status");
        e.createdAt        = doc.getString("createdAt");
        e.source           = doc.getString("source") != null ? doc.getString("source") : "internal";
        return e;
    }

    // -------------------------------------------------------------------------
    // API response representation
    // -------------------------------------------------------------------------

    /**
     * Produces the JSON representation used in all API responses.
     *
     * @return {@link JSONObject} with all event fields
     */
    public JSONObject toJson() {
        return new JSONObject()
                .put("eventId",          eventId)
                .put("publisherId",      publisherId)
                .put("title",            title)
                .put("description",      description)
                .put("type",             type)
                .put("date",             date)
                .put("venue",            venue)
                .put("latitude",         latitude)
                .put("longitude",        longitude)
                .put("cost",             cost)
                .put("maxParticipants",  maxParticipants)
                .put("currentAttendees", currentAttendees)
                .put("status",           status)
                .put("createdAt",        createdAt)
                .put("source",           source);
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String  getEventId()           { return eventId; }
    public String  getPublisherId()       { return publisherId; }
    public String  getTitle()             { return title; }
    public String  getDescription()       { return description; }
    public String  getType()              { return type; }
    public String  getDate()              { return date; }
    public String  getVenue()             { return venue; }
    public double  getLatitude()          { return latitude; }
    public double  getLongitude()         { return longitude; }
    public double  getCost()              { return cost; }
    public int     getMaxParticipants()   { return maxParticipants; }
    public int     getCurrentAttendees()  { return currentAttendees; }
    public String  getStatus()            { return status; }
    public String  getCreatedAt()         { return createdAt; }
    public String  getSource()            { return source; }

    public void setEventId(String eventId)                     { this.eventId          = eventId; }
    public void setPublisherId(String publisherId)             { this.publisherId      = publisherId; }
    public void setTitle(String title)                         { this.title            = title; }
    public void setDescription(String description)             { this.description      = description; }
    public void setType(String type)                           { this.type             = type; }
    public void setDate(String date)                           { this.date             = date; }
    public void setVenue(String venue)                         { this.venue            = venue; }
    public void setLatitude(double latitude)                   { this.latitude         = latitude; }
    public void setLongitude(double longitude)                 { this.longitude        = longitude; }
    public void setCost(double cost)                           { this.cost             = cost; }
    public void setMaxParticipants(int maxParticipants)        { this.maxParticipants  = maxParticipants; }
    public void setCurrentAttendees(int currentAttendees)      { this.currentAttendees = currentAttendees; }
    public void setStatus(String status)                       { this.status           = status; }
    public void setCreatedAt(String createdAt)                 { this.createdAt        = createdAt; }
    public void setSource(String source)                       { this.source           = source; }
}
