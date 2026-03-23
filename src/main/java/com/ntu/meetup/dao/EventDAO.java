package com.ntu.meetup.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.*;
import com.ntu.meetup.model.Event;
import com.ntu.meetup.util.MongoConnectionManager;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public class EventDAO {

    private static final Logger log = LoggerFactory.getLogger(EventDAO.class);
    private static final String COLLECTION_NAME = "events";

    private final MongoCollection<Document> collection;

    public EventDAO() {
        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        this.collection  = db.getCollection(COLLECTION_NAME);
    }

    public String insertEvent(Event event) {
        log.debug("Inserting event: title={}", event.getTitle());
        collection.insertOne(event.toDocument());
        return event.getEventId();
    }

    public Optional<Event> findById(String eventId) {
        Document doc = collection.find(Filters.eq("eventId", eventId)).first();
        return Optional.ofNullable(doc).map(Event::fromDocument);
    }

    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        collection.find()
                  .sort(Sorts.ascending("date"))
                  .forEach(doc -> events.add(Event.fromDocument(doc)));
        return events;
    }

    public List<Event> findByFilters(Map<String, String> filters) {
        List<Bson> conditions = buildEventSearchFilter(filters);

        List<Event> events = new ArrayList<>();
        Bson combinedFilter = conditions.isEmpty()
                ? new Document()
                : Filters.and(conditions);

        collection.find(combinedFilter)
                  .sort(Sorts.ascending("date"))
                  .forEach(doc -> events.add(Event.fromDocument(doc)));
        return events;
    }

    private List<Bson> buildEventSearchFilter(Map<String, String> filters) {
        List<Bson> conditions = new ArrayList<>();

        if (filters.containsKey("type") && !filters.get("type").isBlank()) {
            conditions.add(Filters.eq("type", filters.get("type").toUpperCase()));
        }

        if (filters.containsKey("venue") && !filters.get("venue").isBlank()) {
            // case-insensitive partial match
            conditions.add(Filters.regex("venue",
                    Pattern.compile(Pattern.quote(filters.get("venue")), Pattern.CASE_INSENSITIVE)));
        }

        if (filters.containsKey("date") && !filters.get("date").isBlank()) {
            // prefix match so "2026-03" picks up all events in March
            conditions.add(Filters.regex("date",
                    Pattern.compile("^" + Pattern.quote(filters.get("date")))));
        }

        if (filters.containsKey("keyword") && !filters.get("keyword").isBlank()) {
            String kw = Pattern.quote(filters.get("keyword"));
            Pattern kwPattern = Pattern.compile(kw, Pattern.CASE_INSENSITIVE);
            conditions.add(Filters.or(
                    Filters.regex("title",       kwPattern),
                    Filters.regex("description", kwPattern)));
        }

        if ("true".equalsIgnoreCase(filters.get("free"))) {
            conditions.add(Filters.eq("cost", 0.0));
        }

        return conditions;
    }

    public void updateEvent(String eventId, Document updates) {
        collection.updateOne(
                Filters.eq("eventId", eventId),
                new Document("$set", updates));
    }

    public void cancelEvent(String eventId) {
        collection.updateOne(
                Filters.eq("eventId", eventId),
                new Document("$set", new Document("status", "CANCELLED")));
    }

    // atomically increments attendee count only if still below capacity
    // returns null if the event is already full
    public Document atomicIncrementAttendees(String eventId, int maxParticipants) {
        return collection.findOneAndUpdate(
                Filters.and(
                        Filters.eq("eventId", eventId),
                        Filters.lt("currentAttendees", maxParticipants)),
                Updates.inc("currentAttendees", 1),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
    }

    // atomically decrements attendee count, won't go below 0
    public Document atomicDecrementAttendees(String eventId) {
        return collection.findOneAndUpdate(
                Filters.and(
                        Filters.eq("eventId", eventId),
                        Filters.gt("currentAttendees", 0)),
                Updates.inc("currentAttendees", -1),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
    }
}
