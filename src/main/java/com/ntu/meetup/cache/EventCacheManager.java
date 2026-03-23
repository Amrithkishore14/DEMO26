package com.ntu.meetup.cache;

import com.ntu.meetup.model.Event;
import com.ntu.meetup.util.PropertiesLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * In-memory cache for the merged event list (internal + Ticketmaster).
 *
 * <h3>Purpose</h3>
 * The GET /api/events endpoint merges results from MongoDB and the Ticketmaster
 * external API. Hitting Ticketmaster on every request would add ~200–500 ms of
 * latency per call. This cache holds the last-fetched merged list and serves
 * it for {@code cache.ttl.seconds} before refreshing, trading slight staleness
 * for significantly lower response times and fewer outbound API calls.
 *
 * <h3>Thread safety</h3>
 * The cached payload is wrapped in an {@link AtomicReference}, so reads and
 * writes are always atomic without requiring explicit synchronisation on the
 * read path. The write path (cache refresh) is not guarded against thundering-herd
 * — two concurrent expirations may both fetch fresh data and write it. The
 * result is correct (both writes produce the same data) and the double-fetch
 * occurs at most once per TTL window, which is acceptable.
 */
public class EventCacheManager {

    private static final Logger log = LoggerFactory.getLogger(EventCacheManager.class);

    // -------------------------------------------------------------------------
    // Singleton — Jersey creates a new resource/service instance per request,
    // so the cache must live in a single static instance shared across all of
    // them.  Double-checked locking is unnecessary here because the JVM class
    // loader guarantees that the static initialiser runs exactly once.
    // -------------------------------------------------------------------------
    private static final EventCacheManager INSTANCE = new EventCacheManager();

    public static EventCacheManager getInstance() {
        return INSTANCE;
    }

    /** Seconds before a cached result is considered stale. */
    private final long ttlSeconds;

    /** Thread-safe reference to the current cached payload. */
    private final AtomicReference<CachedPayload> cacheRef = new AtomicReference<>();

    /**
     * Private constructor — use {@link #getInstance()} instead.
     * Reads TTL from application.properties; falls back to 300 s if absent.
     */
    private EventCacheManager() {
        this.ttlSeconds = PropertiesLoader.getInt("cache.ttl.seconds", 300);
        log.info("EventCacheManager initialised with TTL={} seconds", ttlSeconds);
    }

    /**
     * Returns {@code true} if a valid, non-expired cache entry exists.
     *
     * @return whether fresh cached data is available
     */
    public boolean isCacheValid() {
        CachedPayload payload = cacheRef.get();
        return payload != null && Instant.now().isBefore(payload.expiresAt);
    }

    /**
     * Returns the cached event list. Callers should always check
     * {@link #isCacheValid()} first; if the cache is invalid this returns
     * an empty list rather than null.
     *
     * @return cached events, or empty list if cache is invalid
     */
    public List<Event> getCachedEvents() {
        CachedPayload payload = cacheRef.get();
        if (payload == null || Instant.now().isAfter(payload.expiresAt)) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(payload.events);
    }

    /**
     * Replaces the current cache entry with a fresh list of events.
     * The new entry expires at {@code now + ttlSeconds}.
     *
     * @param freshEvents the newly fetched merged event list
     */
    public void updateCache(List<Event> freshEvents) {
        Instant expiry = Instant.now().plusSeconds(ttlSeconds);
        cacheRef.set(new CachedPayload(freshEvents, expiry));
        log.debug("Event cache updated: {} events, expires at {}", freshEvents.size(), expiry);
    }

    /**
     * Forces the cache to expire immediately, causing the next read to
     * trigger a fresh fetch. Used after event creation, update, or cancellation
     * to prevent stale data from being served.
     */
    public void invalidateEventCache() {
        cacheRef.set(null);
        log.debug("Event cache invalidated");
    }

    // -------------------------------------------------------------------------
    // Private inner record — holds a snapshot and its expiry timestamp
    // -------------------------------------------------------------------------

    private static final class CachedPayload {
        final List<Event> events;
        final Instant     expiresAt;

        CachedPayload(List<Event> events, Instant expiresAt) {
            this.events    = events;
            this.expiresAt = expiresAt;
        }
    }
}
