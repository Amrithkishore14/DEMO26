# ISYS40061 — Service-Oriented Cloud Technologies
## Coursework Report: Software Application Integration using Web Services

**Student:** [Your Name]
**Student ID:** [Your ID]
**Date:** March 2026
**Module Leader:** Dr Taha Osman

---

## 1. Self-Evaluation of Achieved Implementation

### 1.1 Functional Description

The NTU Meet-Up Booking System is a full-stack, service-oriented web application that enables students to create, search, and book events, integrating multiple external REST APIs within a Dockerised deployment. The system exposes a RESTful API built with Java 17 and JAX-RS (Jersey 3.1.3), deployed on Apache Tomcat 10.1, backed by MongoDB 6.0 for persistent storage.

**Core capabilities implemented:**

| Feature | Endpoint | Description |
|---------|----------|-------------|
| Student registration & login | `POST /api/students/register`, `POST /api/students/login` | JWT-style Bearer token session stored in MongoDB with 24-hour TTL index |
| Create event | `POST /api/events` | Authenticated; publishes event with type, date, venue, cost, capacity |
| List/search events | `GET /api/events`, `GET /api/events/search` | Multi-criteria filtering (type, venue, date, keyword, free); merged internal + Ticketmaster results |
| Book event | `POST /api/bookings` | Atomic capacity check using MongoDB `findOneAndUpdate` with conditional filter |
| Cancel booking | `DELETE /api/bookings/{id}` | Decrements attendee count atomically |
| Post-event rating | `POST /api/ratings` | 1–5 star rating with comment; blocked until event date has passed |
| Admin dashboard | `GET /api/admin/analytics`, `GET /api/admin/users`, `DELETE /api/admin/events/{id}` | Protected by `isAdmin` flag |
| Weather at event venue | `GET /api/events/{id}` | OpenWeatherMap API called for lat/lon geocoded via Nominatim |
| Nearby public events | `GET /api/events/nearby` | Ticketmaster Discovery API v2 for externally sourced events |

### 1.2 Architecture Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                    JSP + Bootstrap 5 Client                       │
│   (login, dashboard, events, bookings, ratings, admin panel)      │
└──────────────────────┬───────────────────────────────────────────┘
                       │ HTTP / fetch()
┌──────────────────────▼───────────────────────────────────────────┐
│              Jersey 3.1.3 REST API  /api/*                        │
│  StudentResource │ EventResource │ BookingResource │ RatingResource│
│  AdminResource   │ AuthFilter (@Secured NameBinding)              │
│                  │                                                │
│          EventCacheManager (AtomicReference, TTL=300s)            │
└──────────┬───────────────────────┬──────────────────────────────┘
           │                       │
┌──────────▼──────┐    ┌───────────▼──────────────────────────────┐
│  MongoDB 6.0    │    │         External REST APIs                 │
│  meetup_db      │    │  • Ticketmaster Discovery API v2           │
│  (Docker)       │    │  • OpenWeatherMap Current Weather API      │
│                 │    │  • Nominatim Geocoding (OpenStreetMap)     │
└─────────────────┘    └──────────────────────────────────────────┘
```

### 1.3 Major Design Decisions

**1. AtomicReference-based in-memory cache.** The `GET /api/events` endpoint merges MongoDB results with the Ticketmaster API (~200–500 ms network latency). Rather than hitting Ticketmaster on every request, `EventCacheManager` wraps the merged event list in a `java.util.concurrent.atomic.AtomicReference`. Cache reads require no locking, while the write path accepts occasional thundering-herd double-fetches (acceptable, as both threads produce identical data). TTL is configurable via `application.properties` (`cache.ttl.seconds=300`). Cache-bypass search (`/api/events/search?type=SPORT`) explicitly skips the cache to deliver real-time filtered results. The `X-Cache: HIT/MISS` response header allows cache behaviour to be verified directly in JMeter or browser DevTools.

**2. Atomic attendee management.** MongoDB `findOneAndUpdate` with a conditional filter (`currentAttendees < maxParticipants`) guarantees that overbooking cannot occur under concurrent load, removing the need for application-level synchronisation.

**3. Session-based authentication with MongoDB TTL index.** Sessions are persisted in a dedicated `sessions` collection with a 24-hour TTL index (`expireAfterSeconds`). This provides automatic cleanup without a scheduler and allows stateless horizontal scaling of the Tomcat tier — any replica can validate a Bearer token against MongoDB.

**4. @Secured NameBinding.** A custom JAX-RS `@NameBinding` annotation (`@Secured`) applies `AuthenticationFilter` only to endpoints that require it, avoiding reflection overhead on public endpoints.

**5. Docker Compose.** A two-service `docker-compose.yml` orchestrates `mongodb:6.0` and `tomcat:10.1-jdk17`. The WAR is built via `mvn clean package -DskipTests` and mounted into the Tomcat webapps directory, simplifying CI/CD.

---

## 2. Olympus Repository Link

> **Repository:** [Insert Olympus repository URL here]

---

## 3. Section C — QoS Analysis and Enhancement (≤ 800 words)

### 3.1 SOA Performance and Scalability Challenges

Service-Oriented Architecture (SOA) improves modularity and reusability but introduces inherent Quality of Service (QoS) constraints when service demand grows.

**Network latency amplification.** In composed services, each outbound API call adds latency. The `GET /api/events` endpoint must query MongoDB *and* call the Ticketmaster Discovery API before returning a response. At moderate concurrency this compounds into response times of 200–500 ms. As concurrent client connections increase (i.e., higher thread contention on the Tomcat connector pool), queued requests can breach timeout thresholds, as evidenced in the pre-cache JMeter run (see Figure 1).

**Payload size and serialisation overhead.** JSON serialisation of large event arrays is CPU-bound. As the number of events stored grows, serialising a merged internal-plus-Ticketmaster payload on every request increases both latency and bandwidth consumption. This is particularly significant in SOA because consumer applications may reside behind slow mobile networks where large payloads produce disproportionate client-side delays.

**Thundering herd on cache expiry.** When a shared cache expires under concurrent load, multiple threads simultaneously detect a stale cache and each independently trigger a fresh external API call. This creates a burst of outbound requests that can overwhelm rate-limited external services.

**Stateful session lookup overhead.** Every authenticated request requires a MongoDB query to validate the Bearer token. At high concurrency, this adds an extra round-trip to the database per request, compressing throughput.

### 3.2 JMeter QoS Testing

Testing was performed using Apache JMeter (test plan: `jmeter/meetup-qos-test.jmx`) against the locally deployed Docker stack. The plan modelled three request types with progressive thread ramp-up over 35 seconds:

| Sampler | Purpose | Threads |
|---------|---------|---------|
| GET /api/events — Cache Warm-Up | Prime cache before load test | 1 |
| GET /api/events — List All Events | Simulates student browsing (cached path) | 800 |
| GET /api/events/search?type=SPORT (cache bypass) | Simulates type-filtered search (live Ticketmaster call) | 150 |

**Run 1 — Before cache warm-up (Figure 1 — 22/03/26, 20:22–20:23):**

The initial run without a primed cache recorded an APDEX score of 0.158 against a 500 ms toleration threshold, with a **84.12% failure rate**. The `GET /api/events` sampler returned APDEX 0.000 because cold requests triggered simultaneous Ticketmaster API calls at high concurrency, saturating connection threads and producing HTTP 500 or timeout responses.

> *(Insert Figure 1: JMeter Dashboard — Run 1 showing 84.12% FAIL and APDEX 0.158)*

**Run 2 — After cache implementation and warm-up (Figures 2–4 — 22/03/26, 20:29–20:30):**

Following the implementation of `EventCacheManager` and execution of the warm-up sampler, the results improved dramatically:

| Metric | Value |
|--------|-------|
| Total samples | 951 |
| Failures | 0 (0.00%) |
| APDEX (all samplers) | **1.000** |
| Average response time — cached `/api/events` | **5.26 ms** |
| Average response time — cache bypass search | **228.58 ms** |
| 90th percentile — cached | 9 ms |
| 90th percentile — bypass | 278 ms |
| Peak throughput | **26.94 transactions/sec** |
| Max response time | 368 ms |

> *(Insert Figure 2: JMeter Dashboard — Run 2 showing 100% PASS and APDEX 1.000)*

> *(Insert Figure 3: Total Transactions Per Second — linear ramp from ~2 to ~14 TPS with zero failures)*

> *(Insert Figure 4: Response Time Percentiles Over Time — 90th pct ~200 ms, Max ~375 ms at peak load)*

The cached path served responses **43× faster** (5.26 ms vs 228.58 ms) than the live Ticketmaster call path. The `X-Cache: HIT` response header confirmed cache utilisation in every browser-level inspection (shown in terminal output in the IDE screenshot).

### 3.3 Implemented Solution: Server-Side In-Memory Caching

**Solution:** A singleton `EventCacheManager` (lock-free `AtomicReference<CachedPayload>`) stores the merged event list with a configurable TTL (`cache.ttl.seconds`, defaulting to 300 seconds). Cache validity is checked before any outbound Ticketmaster call. On cache miss, a fresh fetch is made and the `AtomicReference` is atomically replaced. Cache invalidation is triggered on event creation, update, or cancellation to prevent stale data.

**Fitness justification:** This solution is appropriate for the implemented service because the event listing endpoint is read-heavy (students browse far more than they create events), data staleness over a 5-minute TTL window is acceptable for a social events platform, and the Ticketmaster API imposes rate limits that make per-request calls unsustainable at scale. The lock-free design avoids introducing a synchronisation bottleneck while the TTL-based invalidation ensures correctness without a background scheduler thread.

**Word count: ~690 words**

---

## 4. Section D — Semantic Web and Linked Data Technologies (≤ 800 words)

### 4.1 Overview of Semantic Web and Linked Open Data

The Semantic Web, first articulated by Berners-Lee, Hendler and Lassila (2001), extends the conventional Web by enabling machines to interpret the meaning of data, not merely its structure. This is achieved through a layered technology stack: the Resource Description Framework (RDF) encodes knowledge as subject–predicate–object triples; OWL (Web Ontology Language) defines formal ontological relationships enabling logical inference; and SPARQL provides a query language for traversing graph-structured data stores. Linked Open Data (LOD) applies these principles to publicly published datasets, interlinking them via dereferenceable URIs so that a query for a concept in one dataset can traverse hyperlinks to enrich results from other datasets (Heath and Bizer, 2011).

The LOD Cloud currently contains over 1,200 interlinked datasets, including DBpedia (a structured mirror of Wikipedia), Wikidata (a community-maintained knowledge graph), GeoNames (geographic identifiers and feature data), and the LinkedGeoData project (OpenStreetMap in RDF). These datasets publish entities such as venues, cities, event types, and cultural categories with stable URIs and RDF descriptions, making them a rich foundation for a recommender service.

### 4.2 Potential Application to the Meet-Up Booking System

The current system stores student profiles with basic attributes (name, email) and event registrations. A Linked Open Data-powered recommender could enrich both dimensions to generate contextually relevant, personalised event suggestions.

**Step 1 — Identifying suitable LOD datasets.**

For this use case, three datasets from the LOD Cloud are particularly relevant:

- **Wikidata / DBpedia:** Contains structured descriptions of event types (e.g., `wd:Q33999` for "actor", `wd:Q4504714` for "badminton") with semantic relationships (subClassOf, relatedTo). A SPARQL query to Wikidata's public endpoint could expand a student's registered interest in "SPORT" into related concepts: `badminton → racquet sport → indoor sport → competitive sport`, enabling broader matching.

- **GeoNames:** Provides RDF descriptions of venues and geographic proximity. A student located near Nottingham city centre could be matched to events whose geocoded lat/lon resolves to nearby named places in GeoNames, surfacing relevant events not explicitly tagged with a student's home campus.

- **Schema.org Event vocabulary:** Already used by Ticketmaster (via JSON-LD in HTML responses), `schema:Event` provides a widely adopted ontology for event attributes (location, startDate, eventStatus). Aligning internal event data to Schema.org types would make the system interoperable with LOD consumers.

**Step 2 — Integrating semantic data into the REST architecture.**

The most pragmatic integration path preserves the existing JAX-RS API while adding a semantic enrichment layer:

1. **Profile enrichment at registration.** When a student registers with interests (e.g., `["SPORT", "MUSIC"]`), a background call to the Wikidata SPARQL endpoint (`https://query.wikidata.org/sparql`) expands each interest into a set of related concept URIs using a `wdt:P31`/`wdt:P279` (instance-of/subclass-of) traversal. These URIs are stored alongside the student document in MongoDB.

2. **Event annotation.** When a new event is published, its type and venue are resolved to RDF URIs (e.g., mapping `"SPORT"` to `wd:Q349` — *sport*) and stored as metadata. The Nominatim geocoding already in place can be extended to resolve venues to GeoNames URIs.

3. **SPARQL-based recommendation.** A new `GET /api/recommendations` endpoint would execute a SPARQL query against a locally materialised subset of Wikidata triples (using Apache Jena TDB) or directly against the public Wikidata endpoint. The query finds events whose RDF type URI shares a superclass with any URI in the student's expanded interest set. Results are ranked by graph distance (shorter path = closer match) and returned as a JSON array, maintaining API compatibility with existing clients.

**Comparison to the current workflow-based approach.** The current system uses a workflow-based composition: the Ticketmaster API is called, results are filtered by explicit type string matching, and returned. This is fast but semantically shallow — a student interested in "SPORT" will not see a "FITNESS" or "OUTDOOR" event unless they explicitly search for it. The LOD approach enables *inference*: the system can derive that a yoga workshop is related to fitness, which is a subtype of sport, without the student having to enumerate all subtypes manually. This mirrors how knowledge graphs power recommendation engines in commercial platforms such as Spotify (genre graphs) and Google (Knowledge Panel).

**Challenges.** SPARQL endpoint availability and rate limits, latency of remote queries (~100–500 ms), and the complexity of ontology alignment between internal event types and Wikidata entities are the primary implementation challenges. A hybrid approach — materialising a small offline RDF graph of the most relevant concepts using Apache Jena — would mitigate latency while retaining semantic reasoning capability.

**Word count: ~710 words**

---

## 5. References

Berners-Lee, T., Hendler, J. and Lassila, O. (2001) 'The Semantic Web', *Scientific American*, 284(5), pp. 34–43.

Heath, T. and Bizer, C. (2011) *Linked Data: Evolving the Web into a Global Data Space*. 1st edn. Morgan & Claypool. Available at: http://linkeddatabook.com/

Apache Software Foundation (2024) *Apache JMeter User Manual*. Available at: https://jmeter.apache.org/usermanual/

Fielding, R.T. (2000) *Architectural Styles and the Design of Network-based Software Architectures*. Doctoral dissertation, University of California, Irvine.

MongoDB Inc. (2024) *MongoDB Manual: findOneAndUpdate*. Available at: https://www.mongodb.com/docs/manual/

Wikidata (2024) *Wikidata Query Service*. Wikimedia Foundation. Available at: https://query.wikidata.org/

Ticketmaster (2024) *Discovery API v2 Documentation*. Available at: https://developer.ticketmaster.com/products-and-docs/apis/discovery-api/v2/

OpenWeatherMap (2024) *Current Weather Data API*. Available at: https://openweathermap.org/current

GeoNames (2024) *GeoNames Geographical Database*. Available at: https://www.geonames.org/ontology/documentation.html

---

## Appendix A — JMeter Test Results

### Figure 1: Run 1 — Pre-Cache (20:22–20:23, 22/03/26)

*[Insert Screenshot: JMeter Dashboard showing APDEX 0.158, 84.12% FAIL, 15.88% PASS]*

Key observations:
- Total APDEX: 0.158 — well below acceptable threshold
- GET /api/events (List All Events): APDEX 0.000 — complete failure under concurrent load
- Root cause: Cold cache triggering concurrent Ticketmaster API calls, exhausting HTTP threads

---

### Figure 2: Run 2 — Post-Cache Warm-Up (20:29–20:30, 22/03/26)

*[Insert Screenshot: JMeter Dashboard showing APDEX 1.000, 100% PASS]*

Key observations:
- Total APDEX: 1.000 — perfect score across all samplers
- 951 requests, 0 failures
- Average cached response: 5.26 ms; cache bypass: 228.58 ms

---

### Figure 3: Total Transactions Per Second

*[Insert Screenshot: TPS chart showing linear ramp from ~2 to ~14 TPS, all transactions successful (green)]*

The linear TPS increase reflects the JMeter thread ramp-up schedule. The absence of any red "Transaction-failure" line confirms that the caching layer maintained service stability throughout the load test.

---

### Figure 4: Response Time Percentiles Over Time

*[Insert Screenshot: Response Time Percentiles showing 90th pct ~200 ms, Max ~375 ms at end of 35-second ramp]*

The widening band between median (near 0 ms) and max (~375 ms) is consistent with the cache bypass search sampler (150 threads hitting the live Ticketmaster API), which had a 99th percentile of 362.90 ms. Cached event listing remained at a near-zero median throughout.

---

### Figure 5: VSCode IDE — Cache Validation via X-Cache Headers

*[Insert Screenshot: VSCode terminal showing curl output with X-Cache: MISS then X-Cache: HIT confirming cache behaviour]*

Terminal commands used for cache verification:
```bash
curl -s -D - http://localhost:8080/api/events -o /dev/null | grep -E "X-Cache|Cache-Control"
# First call:  X-Cache: MISS
# Second call: X-Cache: HIT
```

---

## Appendix B — JMeter Test Configuration

Test plan file: `jmeter/meetup-qos-test.jmx` (submitted with code)

| Parameter | Value |
|-----------|-------|
| Thread Group — Cache Warm-Up | 1 thread, 1 loop |
| Thread Group — List All Events | 800 threads, ramp-up 35 s |
| Thread Group — Search (cache bypass) | 150 threads, ramp-up 35 s |
| APDEX Toleration threshold | 500 ms |
| APDEX Frustration threshold | 1,500 ms |
| Connect timeout | 5,000 ms |
| Response timeout | 10,000 ms |

---

*End of report*
