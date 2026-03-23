package com.ntu.meetup.listener;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.ntu.meetup.service.StudentService;
import com.ntu.meetup.util.MongoConnectionManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

@WebListener
public class AppLifecycleListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppLifecycleListener.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        log.info("=== NTU Meet-Up Booking System starting up ===");

        try {
            MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
            provisionDatabaseIndexes(db);
            seedDefaultAdmin();
            log.info("=== Startup complete — application is ready ===");
        } catch (Exception e) {
            log.error("Fatal error during application startup: {}", e.getMessage(), e);
            throw new RuntimeException("Application startup failed", e);
        }
    }

    private void provisionDatabaseIndexes(MongoDatabase db) {
        log.info("Provisioning MongoDB indexes...");

        db.getCollection("students").createIndex(
                Indexes.ascending("email"),
                new IndexOptions().unique(true).name("idx_students_email_unique"));

        db.getCollection("events").createIndex(
                Indexes.ascending("type"),
                new IndexOptions().name("idx_events_type"));
        db.getCollection("events").createIndex(
                Indexes.ascending("date"),
                new IndexOptions().name("idx_events_date"));
        db.getCollection("events").createIndex(
                Indexes.ascending("status"),
                new IndexOptions().name("idx_events_status"));
        db.getCollection("events").createIndex(
                Indexes.ascending("publisherId"),
                new IndexOptions().name("idx_events_publisherId"));

        db.getCollection("bookings").createIndex(
                Indexes.ascending("studentId", "eventId"),
                new IndexOptions().unique(true).name("idx_bookings_student_event_unique"));

        // TTL index so expired sessions get cleaned up automatically by MongoDB
        db.getCollection("sessions").createIndex(
                Indexes.ascending("expiresAt"),
                new IndexOptions()
                        .expireAfter(0L, TimeUnit.SECONDS)
                        .name("idx_sessions_expiresAt_ttl"));

        log.info("MongoDB indexes provisioned successfully");
    }

    private void seedDefaultAdmin() {
        new StudentService().registerAdmin("Admin", "admin@gmail.com", "NTUadmin");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        log.info("=== NTU Meet-Up Booking System shutting down ===");
        try {
            MongoConnectionManager.getInstance().close();
            log.info("MongoClient closed cleanly");
        } catch (Exception e) {
            log.warn("Error while closing MongoClient: {}", e.getMessage(), e);
        }
    }
}
