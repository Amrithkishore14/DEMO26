package com.ntu.meetup.service;

import com.ntu.meetup.dao.BookingDAO;
import com.ntu.meetup.dao.EventDAO;
import com.ntu.meetup.exception.DuplicateBookingException;
import com.ntu.meetup.exception.EventFullException;
import com.ntu.meetup.exception.EventNotFoundException;
import com.ntu.meetup.exception.UnauthorisedActionException;
import com.ntu.meetup.model.Booking;
import com.ntu.meetup.model.Event;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingDAO bookingDAO;
    private final EventDAO   eventDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.eventDAO   = new EventDAO();
    }

    public Booking registerAttendee(String studentId, String eventId) {
        Event event = eventDAO.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID " + eventId + " does not exist"));

        if (!"OPEN".equals(event.getStatus())) {
            throw new IllegalStateException(
                    "Event '" + event.getTitle() + "' is not accepting bookings (status: " + event.getStatus() + ")");
        }

        bookingDAO.findByStudentAndEvent(studentId, eventId).ifPresent(existing -> {
            throw new DuplicateBookingException(
                    "You already have a booking for this event (bookingId: " + existing.getBookingId() + ")");
        });

        // atomic increment — returns null if already full
        Document updatedEvent = eventDAO.atomicIncrementAttendees(eventId, event.getMaxParticipants());
        if (updatedEvent == null) {
            throw new EventFullException("Event '" + event.getTitle() + "' is fully booked");
        }

        Booking booking = new Booking(
                UUID.randomUUID().toString(),
                studentId,
                eventId,
                Instant.now().toString());
        bookingDAO.insertBooking(booking);

        // mark as FULL if we just hit capacity
        int newCount = updatedEvent.getInteger("currentAttendees", 0);
        if (newCount >= event.getMaxParticipants()) {
            eventDAO.updateEvent(eventId, new Document("status", "FULL"));
            log.info("Event marked FULL: eventId={}", eventId);
        }

        log.info("Booking confirmed: bookingId={}, studentId={}, eventId={}",
                booking.getBookingId(), studentId, eventId);
        return booking;
    }

    public List<Booking> retrieveStudentBookings(String studentId) {
        return bookingDAO.findByStudentId(studentId);
    }

    public void cancelAttendeeBooking(String bookingId, String requestorId) {
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Booking with ID " + bookingId + " does not exist"));

        if (!booking.getStudentId().equals(requestorId)) {
            throw new UnauthorisedActionException("You can only cancel your own bookings");
        }

        bookingDAO.deleteBooking(bookingId);

        // decrement attendee count and reopen the event if it was previously full
        Document updatedEvent = eventDAO.atomicDecrementAttendees(booking.getEventId());
        if (updatedEvent != null) {
            String currentStatus = updatedEvent.getString("status");
            if ("FULL".equals(currentStatus)) {
                eventDAO.updateEvent(booking.getEventId(), new Document("status", "OPEN"));
                log.info("Event re-opened after cancellation: eventId={}", booking.getEventId());
            }
        }

        log.info("Booking cancelled: bookingId={}, studentId={}", bookingId, requestorId);
    }
}
