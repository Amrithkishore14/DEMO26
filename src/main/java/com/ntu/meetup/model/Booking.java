package com.ntu.meetup.model;

import org.bson.Document;
import org.json.JSONObject;

/**
 * POJO representing a student's confirmed booking for a specific event.
 *
 * <p>Bookings are append-only — they are created on booking and deleted
 * on cancellation. There is no "update booking" operation, which keeps the
 * data model simple and the audit trail clean.</p>
 */
public class Booking {

    private String bookingId;
    private String studentId;
    private String eventId;
    private String bookedAt;

    public Booking() {}

    public Booking(String bookingId, String studentId, String eventId, String bookedAt) {
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.eventId   = eventId;
        this.bookedAt  = bookedAt;
    }

    // -------------------------------------------------------------------------
    // MongoDB document conversion
    // -------------------------------------------------------------------------

    /**
     * @return MongoDB document for the {@code bookings} collection
     */
    public Document toDocument() {
        return new Document()
                .append("bookingId", bookingId)
                .append("studentId", studentId)
                .append("eventId",   eventId)
                .append("bookedAt",  bookedAt);
    }

    /**
     * @param doc document from the {@code bookings} collection
     * @return populated {@link Booking}
     */
    public static Booking fromDocument(Document doc) {
        return new Booking(
                doc.getString("bookingId"),
                doc.getString("studentId"),
                doc.getString("eventId"),
                doc.getString("bookedAt"));
    }

    // -------------------------------------------------------------------------
    // API response representation
    // -------------------------------------------------------------------------

    /**
     * @return JSON representation for API responses
     */
    public JSONObject toJson() {
        return new JSONObject()
                .put("bookingId", bookingId)
                .put("studentId", studentId)
                .put("eventId",   eventId)
                .put("bookedAt",  bookedAt);
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public String getEventId()   { return eventId; }
    public String getBookedAt()  { return bookedAt; }

    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setEventId(String eventId)     { this.eventId   = eventId; }
    public void setBookedAt(String bookedAt)   { this.bookedAt  = bookedAt; }
}
