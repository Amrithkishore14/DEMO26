package com.ntu.meetup.service;

import com.ntu.meetup.dao.BookingDAO;
import com.ntu.meetup.dao.EventDAO;
import com.ntu.meetup.dao.RatingDAO;
import com.ntu.meetup.exception.DuplicateBookingException;
import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.model.Event;
import com.ntu.meetup.model.Rating;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class RatingService {

    private static final Logger log = LoggerFactory.getLogger(RatingService.class);

    private final RatingDAO  ratingDAO;
    private final EventDAO   eventDAO;
    private final BookingDAO bookingDAO;

    public RatingService() {
        this.ratingDAO  = new RatingDAO();
        this.eventDAO   = new EventDAO();
        this.bookingDAO = new BookingDAO();
    }

    // score must be 1-5, event must have passed, student must have attended
    public Rating submitAttendeeRating(String studentId, String eventId, int score, String comment) {
        Event event = eventDAO.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID " + eventId + " does not exist"));

        enforceEventHasPassed(event);
        enforceStudentAttended(studentId, eventId, event.getTitle());
        enforceNoExistingRating(studentId, eventId);
        validateRatingScore(score);

        Rating rating = new Rating(
                UUID.randomUUID().toString(),
                studentId,
                eventId,
                score,
                comment != null ? comment.trim() : "",
                Instant.now().toString());

        ratingDAO.insertRating(rating);
        log.info("Rating submitted: ratingId={}, studentId={}, eventId={}, score={}",
                rating.getRatingId(), studentId, eventId, score);
        return rating;
    }

    public List<Rating> retrieveEventRatings(String eventId) {
        eventDAO.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID " + eventId + " does not exist"));
        return ratingDAO.findByEventId(eventId);
    }

    public double computeAverageScore(String eventId) {
        return ratingDAO.calculateAverageScore(eventId);
    }

    private void enforceEventHasPassed(Event event) {
        try {
            Instant eventInstant = Instant.parse(event.getDate());
            if (eventInstant.isAfter(Instant.now())) {
                throw new IllegalStateException(
                        "Ratings can only be submitted after the event has taken place");
            }
        } catch (java.time.format.DateTimeParseException e) {
            // if the date can't be parsed just let it through
            log.warn("Could not parse event date '{}' for rating eligibility check", event.getDate());
        }
    }

    private void enforceStudentAttended(String studentId, String eventId, String eventTitle) {
        bookingDAO.findByStudentAndEvent(studentId, eventId)
                .orElseThrow(() -> new IllegalStateException(
                        "You can only rate events you attended. No booking found for event: " + eventTitle));
    }

    private void enforceNoExistingRating(String studentId, String eventId) {
        ratingDAO.findByStudentAndEvent(studentId, eventId).ifPresent(existing -> {
            throw new DuplicateBookingException(
                    "You have already submitted a rating for this event");
        });
    }

    private void validateRatingScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Score must be an integer between 1 and 5 inclusive");
        }
    }
}
