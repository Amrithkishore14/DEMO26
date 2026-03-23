package com.ntu.meetup.util;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

// singleton — one shared MongoClient for the whole app lifetime
public final class MongoConnectionManager {

    private static final Logger log = LoggerFactory.getLogger(MongoConnectionManager.class);

    private static volatile MongoConnectionManager instance;

    private final MongoClient mongoClient;
    private final String databaseName;

    private MongoConnectionManager() {
        // env variable takes priority so the same WAR works in Docker and local dev
        String envUri = System.getenv("MONGODB_URI");
        String uri    = (envUri != null && !envUri.isBlank())
                ? envUri
                : PropertiesLoader.getOrDefault("mongodb.uri", "mongodb://localhost:27017");
        databaseName  = PropertiesLoader.getOrDefault("mongodb.dbname", "meetup_db");
        int maxPool   = PropertiesLoader.getInt("mongo.pool.maxSize", 50);

        log.info("Initialising MongoClient: uri={}, db={}, maxPoolSize={}", uri, databaseName, maxPool);

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .applyToConnectionPoolSettings(builder ->
                        builder.maxSize(maxPool).minSize(5))
                .applyToSocketSettings(builder ->
                        builder.connectTimeout(5_000, TimeUnit.MILLISECONDS)
                               .readTimeout(10_000, TimeUnit.MILLISECONDS))
                .applyToClusterSettings(builder ->
                        builder.serverSelectionTimeout(5_000, TimeUnit.MILLISECONDS))
                .build();

        mongoClient = MongoClients.create(settings);
        log.info("MongoClient initialised successfully");
    }

    // double-checked locking to keep it thread-safe
    public static MongoConnectionManager getInstance() {
        if (instance == null) {
            synchronized (MongoConnectionManager.class) {
                if (instance == null) {
                    instance = new MongoConnectionManager();
                }
            }
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return mongoClient.getDatabase(databaseName);
    }

    public void close() {
        log.info("Closing MongoClient");
        mongoClient.close();
    }
}
