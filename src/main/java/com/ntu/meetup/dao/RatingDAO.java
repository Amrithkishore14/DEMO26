package com.ntu.meetup.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.ntu.meetup.model.Rating;
import com.ntu.meetup.util.MongoConnectionManager;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access object for the {@code ratings} collection.
 */
public class RatingDAO {

    private static final Logger log = LoggerFactory.getLogger(RatingDAO.class);
    private static final String COLLECTION_NAME = "ratings";

    private final MongoCollection<Document> collection;

    public RatingDAO() {
        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        this.collection  = db.getCollection(COLLECTION_NAME);
    }

    /**
     * Persists a new rating.
     *
     * @param rating the rating to store
     */
    public void insertRating(Rating rating) {
        log.debug("Inserting rating: studentId={}, eventId={}, score={}",
                rating.getStudentId(), rating.getEventId(), rating.getScore());
        collection.insertOne(rating.toDocument());
    }

    /**
     * Returns all ratings for a given event.
     *
     * @param eventId the event whose ratings to fetch
     * @return list of ratings, possibly empty
     */
    public List<Rating> findByEventId(String eventId) {
        List<Rating> ratings = new ArrayList<>();
        collection.find(Filters.eq("eventId", eventId))
                  .forEach(doc -> ratings.add(Rating.fromDocument(doc)));
        return ratings;
    }

    /**
     * Checks whether a student has already rated a specific event.
     * Used by {@code RatingService} to enforce the one-rating-per-attendance rule.
     *
     * @param studentId the student's UUID
     * @param eventId   the event's UUID
     * @return {@link Optional} containing the existing rating, or empty
     */
    public Optional<Rating> findByStudentAndEvent(String studentId, String eventId) {
        Document doc = collection.find(
                Filters.and(
                        Filters.eq("studentId", studentId),
                        Filters.eq("eventId",   eventId)))
                .first();
        return Optional.ofNullable(doc).map(Rating::fromDocument);
    }

    /**
     * Computes the mean score of all ratings for a given event.
     *
     * <p>Performs the aggregation in-application rather than via the MongoDB
     * aggregation pipeline to keep the DAO layer simple and avoid accumulating
     * pipeline complexity. For large collections a pipeline average would be
     * more efficient, but event rating counts are bounded and this is acceptable.</p>
     *
     * @param eventId the event to aggregate
     * @return mean score between 1.0 and 5.0, or {@code 0.0} if no ratings exist
     */
    public double calculateAverageScore(String eventId) {
        List<Rating> ratings = findByEventId(eventId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        double total = ratings.stream().mapToInt(Rating::getScore).sum();
        return total / ratings.size();
    }
}
