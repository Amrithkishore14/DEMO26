package com.ntu.meetup.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.ntu.meetup.model.Booking;
import com.ntu.meetup.util.MongoConnectionManager;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDAO {

    private static final Logger log = LoggerFactory.getLogger(BookingDAO.class);
    private static final String COLLECTION_NAME = "bookings";

    private final MongoCollection<Document> collection;

    public BookingDAO() {
        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        this.collection  = db.getCollection(COLLECTION_NAME);
    }

    public void insertBooking(Booking booking) {
        log.debug("Inserting booking: studentId={}, eventId={}", booking.getStudentId(), booking.getEventId());
        collection.insertOne(booking.toDocument());
    }

    public List<Booking> findByStudentId(String studentId) {
        List<Booking> bookings = new ArrayList<>();
        collection.find(Filters.eq("studentId", studentId))
                  .forEach(doc -> bookings.add(Booking.fromDocument(doc)));
        return bookings;
    }

    public List<Booking> findByEventId(String eventId) {
        List<Booking> bookings = new ArrayList<>();
        collection.find(Filters.eq("eventId", eventId))
                  .forEach(doc -> bookings.add(Booking.fromDocument(doc)));
        return bookings;
    }

    // used to detect duplicate bookings and also to verify attendance before rating
    public Optional<Booking> findByStudentAndEvent(String studentId, String eventId) {
        Document doc = collection.find(
                Filters.and(
                        Filters.eq("studentId", studentId),
                        Filters.eq("eventId",   eventId)))
                .first();
        return Optional.ofNullable(doc).map(Booking::fromDocument);
    }

    public boolean deleteBooking(String bookingId) {
        long deletedCount = collection.deleteOne(Filters.eq("bookingId", bookingId)).getDeletedCount();
        return deletedCount > 0;
    }

    public Optional<Booking> findById(String bookingId) {
        Document doc = collection.find(Filters.eq("bookingId", bookingId)).first();
        return Optional.ofNullable(doc).map(Booking::fromDocument);
    }
}
