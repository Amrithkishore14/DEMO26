package com.ntu.meetup.model;

import org.bson.Document;
import org.json.JSONObject;

/**
 * POJO representing a student's rating for an event they attended.
 *
 * <p>A rating can only be submitted after the event's date has passed and
 * the student has a confirmed booking for that event. Both constraints are
 * enforced in {@code RatingService} before this object is ever persisted.</p>
 *
 * <p>Score is validated as an integer in the range [1, 5]. Using an {@code int}
 * rather than {@code double} enforces discrete scoring, which is conventional
 * for star-rating UIs.</p>
 */
public class Rating {

    private String ratingId;
    private String studentId;
    private String eventId;
    private int    score;
    private String comment;
    private String ratedAt;

    public Rating() {}

    public Rating(String ratingId, String studentId, String eventId,
                  int score, String comment, String ratedAt) {
        this.ratingId  = ratingId;
        this.studentId = studentId;
        this.eventId   = eventId;
        this.score     = score;
        this.comment   = comment;
        this.ratedAt   = ratedAt;
    }

    // -------------------------------------------------------------------------
    // MongoDB document conversion
    // -------------------------------------------------------------------------

    /**
     * @return MongoDB document for the {@code ratings} collection
     */
    public Document toDocument() {
        return new Document()
                .append("ratingId",  ratingId)
                .append("studentId", studentId)
                .append("eventId",   eventId)
                .append("score",     score)
                .append("comment",   comment)
                .append("ratedAt",   ratedAt);
    }

    /**
     * @param doc document from the {@code ratings} collection
     * @return populated {@link Rating}
     */
    public static Rating fromDocument(Document doc) {
        return new Rating(
                doc.getString("ratingId"),
                doc.getString("studentId"),
                doc.getString("eventId"),
                doc.getInteger("score", 0),
                doc.getString("comment"),
                doc.getString("ratedAt"));
    }

    // -------------------------------------------------------------------------
    // API response representation
    // -------------------------------------------------------------------------

    /**
     * @return JSON representation for API responses
     */
    public JSONObject toJson() {
        return new JSONObject()
                .put("ratingId",  ratingId)
                .put("studentId", studentId)
                .put("eventId",   eventId)
                .put("score",     score)
                .put("comment",   comment != null ? comment : "")
                .put("ratedAt",   ratedAt);
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String getRatingId()  { return ratingId; }
    public String getStudentId() { return studentId; }
    public String getEventId()   { return eventId; }
    public int    getScore()     { return score; }
    public String getComment()   { return comment; }
    public String getRatedAt()   { return ratedAt; }

    public void setRatingId(String ratingId)   { this.ratingId  = ratingId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setEventId(String eventId)     { this.eventId   = eventId; }
    public void setScore(int score)            { this.score     = score; }
    public void setComment(String comment)     { this.comment   = comment; }
    public void setRatedAt(String ratedAt)     { this.ratedAt   = ratedAt; }
}
