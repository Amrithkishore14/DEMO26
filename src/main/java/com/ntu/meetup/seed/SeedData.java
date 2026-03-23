package com.ntu.meetup.seed;

import com.mongodb.client.MongoDatabase;
import com.ntu.meetup.model.Booking;
import com.ntu.meetup.model.Event;
import com.ntu.meetup.model.Rating;
import com.ntu.meetup.model.Student;
import com.ntu.meetup.util.MongoConnectionManager;
import com.ntu.meetup.util.PasswordHasher;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Standalone seed utility — populates meetup_db with 25 realistic events,
 * 4 students, bookings and ratings for demonstration purposes.
 *
 * Run: mvn exec:java -Dexec.mainClass="com.ntu.meetup.seed.SeedData"
 */
public class SeedData {

    public static void main(String[] args) {
        System.out.println("=== NTU Meet-Up Seed Data Loader ===");
        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();

        long studentCount = db.getCollection("students").countDocuments();
        if (studentCount > 0) {
            System.out.println("Database already has data — skipping. Drop collections first to re-seed.");
            MongoConnectionManager.getInstance().close();
            return;
        }

        Instant now = Instant.now();

        // ── Students ─────────────────────────────────────────────────────
        String aliceId = UUID.randomUUID().toString();
        String bobId   = UUID.randomUUID().toString();
        String carolId = UUID.randomUUID().toString();
        String danId   = UUID.randomUUID().toString();

        List<Student> students = List.of(
            new Student(aliceId, "Alice Chen",   "alice@ntu.ac.uk",  PasswordHasher.hash("Password1"), now.toString()),
            new Student(bobId,   "Bob Patel",    "bob@ntu.ac.uk",    PasswordHasher.hash("Password2"), now.toString()),
            new Student(carolId, "Carol Smith",  "carol@ntu.ac.uk",  PasswordHasher.hash("Password3"), now.toString()),
            new Student(danId,   "Dan Nguyen",   "dan@ntu.ac.uk",    PasswordHasher.hash("Password4"), now.toString())
        );
        students.forEach(s -> db.getCollection("students").insertOne(s.toDocument()));
        System.out.println("Inserted " + students.size() + " students");

        // ── 25 Events ─────────────────────────────────────────────────────

        // ─── SPORT (5) ───
        Event e1 = build(aliceId, "Friday Badminton Tournament",
            "Compete in our weekly badminton tournament at the NTU Sports Hall. Singles and doubles brackets available. All skill levels welcome — from beginners to competitive players. Rackets provided.",
            "SPORT", now.plus(3, ChronoUnit.DAYS),
            "NTU Clifton Campus Sports Hall, Nottingham", 52.9065, -1.1695, 0.0, 20, 4, "OPEN");

        Event e2 = build(bobId, "5-a-Side Football League — Week 4",
            "Weekly 5-a-side football at Harvey Hadden Sports Village. Teams of 5, 20-minute halves. Running league table updated each week. Boots recommended, bibs provided.",
            "SPORT", now.plus(5, ChronoUnit.DAYS),
            "Harvey Hadden Sports Village, Nottingham", 52.9795, -1.1952, 3.0, 30, 22, "OPEN");

        Event e3 = build(carolId, "Morning Yoga in the Park",
            "Outdoor sunrise yoga session in Wollaton Park. Suitable for all levels. Bring your own mat — we provide the good vibes. Mindfulness and breathwork included.",
            "SPORT", now.plus(2, ChronoUnit.DAYS),
            "Wollaton Park, Nottingham", 52.9477, -1.2108, 0.0, 25, 9, "OPEN");

        Event e4 = build(danId, "NTU Swimming Gala",
            "Annual inter-department swimming gala at the David Ross Sports Village pool. Multiple events from 50m freestyle to relay. Register your preferred events at sign-in.",
            "SPORT", now.plus(14, ChronoUnit.DAYS),
            "David Ross Sports Village, NTU, Nottingham", 52.9399, -1.1872, 2.0, 60, 38, "OPEN");

        Event e5 = build(aliceId, "Rock Climbing Taster Session",
            "Never tried rock climbing? This is your chance! Our qualified instructors will guide you through bouldering basics at the NTU climbing wall. Shoes and harnesses provided.",
            "SPORT", now.plus(7, ChronoUnit.DAYS),
            "NTU Clifton Campus, Nottingham", 52.9065, -1.1695, 5.0, 12, 5, "OPEN");

        // ─── CONCERT (4) ───
        Event e6 = build(bobId, "Jazz Night at Rescue Rooms",
            "An intimate evening of student jazz performances in one of Nottingham's most iconic venues. Expect smooth saxophone, piano and vocal performances. Doors open 7pm, show starts 7:30pm.",
            "CONCERT", now.plus(10, ChronoUnit.DAYS),
            "Rescue Rooms, Nottingham", 52.9533, -1.1467, 0.0, 80, 35, "OPEN");

        Event e7 = build(carolId, "Acoustic Open Mic Evening",
            "Monthly open mic night welcoming all musicians — solo, duo or band. 10-minute slots available to sign up on the night. Warm and supportive crowd, free drinks for performers.",
            "CONCERT", now.plus(6, ChronoUnit.DAYS),
            "Rough Trade Nottingham, 5 Broad Street", 52.9529, -1.1482, 0.0, 60, 18, "OPEN");

        Event e8 = build(danId, "NTU Battle of the Bands",
            "The biggest student music event of the semester! Six bands compete for a £500 prize and recording studio time. Voted by live audience. Genre-diverse lineup from indie rock to grime.",
            "CONCERT", now.plus(21, ChronoUnit.DAYS),
            "Nottingham Trent Students Union, Shakespeare Street", 52.9553, -1.1477, 4.0, 200, 87, "OPEN");

        Event e9 = build(aliceId, "Classical Piano Recital",
            "NTU Music Society presents an evening of classical piano. Featuring works by Chopin, Debussy and Ravel performed by final-year music students. Elegant and intimate setting.",
            "CONCERT", now.plus(16, ChronoUnit.DAYS),
            "NTU Newton Building Auditorium, Nottingham", 52.9559, -1.1471, 0.0, 50, 29, "OPEN");

        // ─── STUDY (4) ───
        Event e10 = build(carolId, "Data Structures & Algorithms Revision",
            "Collaborative revision session for the DSA module. Work through past papers, discuss tricky algorithm questions and share revision techniques. Past papers and model answers provided.",
            "STUDY", now.plus(4, ChronoUnit.DAYS),
            "NTU Boots Library, Level 3, Nottingham", 52.9559, -1.1471, 0.0, 15, 11, "OPEN");

        Event e11 = build(bobId, "Python for Data Science Workshop",
            "Hands-on workshop covering NumPy, Pandas and Matplotlib. Bring your laptop with Anaconda installed. We'll work through real datasets and build visualisations from scratch.",
            "STUDY", now.plus(8, ChronoUnit.DAYS),
            "NTU Clifton Campus Computer Lab B14, Nottingham", 52.9065, -1.1695, 0.0, 20, 14, "OPEN");

        Event e12 = build(danId, "Final Year Project Support Clinic",
            "Peer support session for final-year students working on their dissertations and projects. Bring your draft, your problems and your questions. Mentors from each department available.",
            "STUDY", now.plus(1, ChronoUnit.DAYS),
            "NTU Chaucer Building Study Space, Nottingham", 52.9553, -1.1473, 0.0, 30, 8, "OPEN");

        Event e13 = build(aliceId, "Machine Learning Study Group",
            "Weekly machine learning study group covering the ISYS module content. This week: neural networks and backpropagation. Pre-reading materials shared in WhatsApp group — ask to join.",
            "STUDY", now.plus(9, ChronoUnit.DAYS),
            "NTU Library Quiet Study Zone, Nottingham", 52.9559, -1.1471, 0.0, 10, 7, "OPEN");

        // ─── GAMING (4) ───
        Event e14 = build(aliceId, "Mario Kart Grand Prix",
            "Compete for the title of fastest racer on campus! Double elimination bracket, Nintendo Switch provided. Prizes for 1st, 2nd and 3rd place. Bring your A-game and your trash talk.",
            "GAMING", now.plus(5, ChronoUnit.DAYS),
            "NTU Students Union Games Room, Nottingham", 52.9553, -1.1477, 5.0, 16, 16, "FULL");

        Event e15 = build(bobId, "Dungeons & Dragons One-Shot Adventure",
            "New to D&D or an experienced adventurer? Join us for a self-contained 4-hour adventure! Pre-made characters provided, no experience needed. DM has 5+ years running campaigns.",
            "GAMING", now.plus(12, ChronoUnit.DAYS),
            "NTU Students Union Room 4, Nottingham", 52.9553, -1.1477, 0.0, 6, 4, "OPEN");

        Event e16 = build(carolId, "FIFA 25 Ultimate Tournament",
            "Bracket-style FIFA tournament with £30 prize pot. 1v1 matches, best of 3, knockout rounds. Pre-register your team name. Xbox controllers provided, BYO PS5 controller if preferred.",
            "GAMING", now.plus(11, ChronoUnit.DAYS),
            "NTU Clifton Campus Common Room, Nottingham", 52.9065, -1.1695, 3.0, 24, 16, "OPEN");

        Event e17 = build(danId, "Board Game Marathon Night",
            "8-hour board game marathon! Bring your favourite games or play from our collection of 50+ titles including Catan, Pandemic, Codenames and Ticket to Ride. Snacks and drinks included.",
            "GAMING", now.plus(18, ChronoUnit.DAYS),
            "NTU Students Union, Shakespeare Street, Nottingham", 52.9553, -1.1477, 8.0, 40, 22, "OPEN");

        // ─── SIGHTSEEING (4) ───
        Event e18 = build(bobId, "Nottingham Castle & Caves Tour",
            "Guided tour of Nottingham Castle and the famous underground caves. Discover the city's medieval history, Robin Hood legends and the 1831 reform riots. Guide included, wear comfortable shoes.",
            "SIGHTSEEING", now.plus(15, ChronoUnit.DAYS),
            "Nottingham Castle, Castle Road, Nottingham", 52.9520, -1.1518, 6.0, 20, 13, "OPEN");

        Event e19 = build(carolId, "Lace Market Photography Walk",
            "Explore Nottingham's stunning Victorian Lace Market district through your camera lens. A guided walk highlighting the best architectural shots and hidden gems. All cameras/phones welcome.",
            "SIGHTSEEING", now.plus(6, ChronoUnit.DAYS),
            "High Pavement, Lace Market, Nottingham", 52.9508, -1.1451, 0.0, 15, 7, "OPEN");

        Event e20 = build(danId, "Sherwood Forest Day Trip",
            "Day trip to the legendary Sherwood Forest — home of Robin Hood! Coach departs NTU at 9am, returns by 5pm. Visit the Major Oak, visitor centre and forest trails. Packed lunch recommended.",
            "SIGHTSEEING", now.plus(22, ChronoUnit.DAYS),
            "Sherwood Forest National Nature Reserve, Nottinghamshire", 53.2062, -1.0682, 12.0, 40, 27, "OPEN");

        Event e21 = build(aliceId, "Peak District Hiking Day",
            "Scenic hike through the Peak District — Dovedale Valley route (8 miles, moderate difficulty). Coach from NTU at 8am. Amazing views, natural stepping stones and a pub lunch stop included.",
            "SIGHTSEEING", now.plus(28, ChronoUnit.DAYS),
            "Dovedale, Peak District, Derbyshire", 53.0557, -1.7792, 15.0, 30, 19, "OPEN");

        // ─── SOCIETY & OTHER (4) ───
        Event e22 = build(bobId, "NTU International Food Festival",
            "Celebrate cultures from around the world! Students bring and share traditional dishes from their home countries. Tasting passport provided — visit every stall to win prizes. Free to attend.",
            "SOCIETY", now.plus(13, ChronoUnit.DAYS),
            "NTU City Campus Atrium, Nottingham", 52.9553, -1.1477, 0.0, 150, 64, "OPEN");

        Event e23 = build(carolId, "Coding Hackathon — 24hr Challenge",
            "Annual 24-hour hackathon! Build something amazing from scratch. Solo or teams of up to 4. Theme announced at kickoff. Prizes for best innovation, best UI and best social impact project.",
            "SOCIETY", now.plus(20, ChronoUnit.DAYS),
            "NTU Clifton Campus Engineering Block, Nottingham", 52.9065, -1.1695, 0.0, 80, 45, "OPEN");

        Event e24 = build(danId, "Sustainability Fair & Workshop",
            "Interactive fair focused on sustainable living as a student. Workshops on zero-waste cooking, upcycling clothes and reducing your carbon footprint. Free plant-based food and reusable gifts.",
            "OTHER", now.plus(17, ChronoUnit.DAYS),
            "NTU Students Union Courtyard, Nottingham", 52.9553, -1.1477, 0.0, 100, 33, "OPEN");

        // ─── PAST Events (3 — for rating demo) ───
        Event e25 = build(aliceId, "End of Semester Social Night",
            "Celebrate the end of semester with your coursemates! DJ set, drinks deals, quiz rounds and photo booth. One of the most anticipated events of the year. Smart-casual dress code.",
            "SOCIETY", now.minus(7, ChronoUnit.DAYS),
            "Rescue Rooms, Nottingham", 52.9533, -1.1467, 5.0, 120, 98, "OPEN");

        Event pastSport = build(bobId, "Cross-Campus 5K Fun Run",
            "Charity 5K run around both NTU campuses. All fitness levels welcome — run, jog or walk. Every finisher gets a medal. Raising money for Nottingham food bank.",
            "SPORT", now.minus(10, ChronoUnit.DAYS),
            "NTU City Campus, Nottingham", 52.9553, -1.1477, 0.0, 50, 41, "OPEN");

        Event pastStudy = build(carolId, "Web Technologies Workshop",
            "Hands-on workshop covering REST APIs, JSON, and HTTP fundamentals. Built a mini booking system from scratch. Ideal preparation for the ISYS40061 coursework.",
            "STUDY", now.minus(5, ChronoUnit.DAYS),
            "NTU Newton Building, Room NT211, Nottingham", 52.9559, -1.1471, 0.0, 25, 20, "OPEN");

        List<Event> events = List.of(e1,e2,e3,e4,e5,e6,e7,e8,e9,e10,e11,e12,e13,e14,e15,e16,e17,e18,e19,e20,e21,e22,e23,e24,e25,pastSport,pastStudy);
        events.forEach(e -> db.getCollection("events").insertOne(e.toDocument()));
        System.out.println("Inserted " + events.size() + " events");

        // ── Bookings — multiple students on past events ─────────────────
        Booking b1 = new Booking(UUID.randomUUID().toString(), bobId,   e25.getEventId(),     now.minus(12, ChronoUnit.DAYS).toString());
        Booking b2 = new Booking(UUID.randomUUID().toString(), carolId, e25.getEventId(),     now.minus(12, ChronoUnit.DAYS).toString());
        Booking b3 = new Booking(UUID.randomUUID().toString(), danId,   e25.getEventId(),     now.minus(11, ChronoUnit.DAYS).toString());
        Booking b4 = new Booking(UUID.randomUUID().toString(), aliceId, pastSport.getEventId(), now.minus(14, ChronoUnit.DAYS).toString());
        Booking b5 = new Booking(UUID.randomUUID().toString(), bobId,   pastSport.getEventId(), now.minus(14, ChronoUnit.DAYS).toString());
        Booking b6 = new Booking(UUID.randomUUID().toString(), carolId, pastStudy.getEventId(), now.minus(8,  ChronoUnit.DAYS).toString());
        List<Booking> bookings = List.of(b1,b2,b3,b4,b5,b6);
        bookings.forEach(b -> db.getCollection("bookings").insertOne(b.toDocument()));
        System.out.println("Inserted " + bookings.size() + " bookings");

        // ── Ratings on past events ───────────────────────────────────────
        Rating r1 = buildRating(bobId,   e25.getEventId(),     5, "Absolutely brilliant night, best social of the year!", now.minus(6, ChronoUnit.DAYS));
        Rating r2 = buildRating(carolId, e25.getEventId(),     4, "Great atmosphere and music. Would have loved more food options.", now.minus(5, ChronoUnit.DAYS));
        Rating r3 = buildRating(danId,   e25.getEventId(),     5, "The DJ was incredible. Already looking forward to next semester!", now.minus(6, ChronoUnit.DAYS));
        Rating r4 = buildRating(aliceId, pastSport.getEventId(), 5, "Amazing run! The route was beautiful and well-organised.", now.minus(9, ChronoUnit.DAYS));
        Rating r5 = buildRating(bobId,   pastSport.getEventId(), 4, "Great event for a great cause. Slightly chaotic at the start but fantastic overall.", now.minus(8, ChronoUnit.DAYS));
        Rating r6 = buildRating(carolId, pastStudy.getEventId(), 5, "Best workshop I've attended at NTU. Incredibly practical and well-taught.", now.minus(4, ChronoUnit.DAYS));
        List<Rating> ratings = List.of(r1,r2,r3,r4,r5,r6);
        ratings.forEach(r -> db.getCollection("ratings").insertOne(r.toDocument()));
        System.out.println("Inserted " + ratings.size() + " ratings");

        System.out.println("=== Seed complete ===");
        System.out.println("Login: alice@ntu.ac.uk / Password1");
        System.out.println("       bob@ntu.ac.uk   / Password2");
        System.out.println("       carol@ntu.ac.uk / Password3");
        System.out.println("       dan@ntu.ac.uk   / Password4");
        MongoConnectionManager.getInstance().close();
    }

    private static Event build(String publisherId, String title, String description,
                               String type, Instant date, String venue,
                               double lat, double lon, double cost,
                               int maxParticipants, int currentAttendees, String status) {
        Event e = new Event();
        e.setEventId(UUID.randomUUID().toString());
        e.setPublisherId(publisherId);
        e.setTitle(title);
        e.setDescription(description);
        e.setType(type);
        e.setDate(date.toString());
        e.setVenue(venue);
        e.setLatitude(lat);
        e.setLongitude(lon);
        e.setCost(cost);
        e.setMaxParticipants(maxParticipants);
        e.setCurrentAttendees(currentAttendees);
        e.setStatus(status);
        e.setCreatedAt(Instant.now().toString());
        e.setSource("internal");
        return e;
    }

    private static Rating buildRating(String studentId, String eventId, int score, String comment, Instant ratedAt) {
        Rating r = new Rating();
        r.setRatingId(UUID.randomUUID().toString());
        r.setStudentId(studentId);
        r.setEventId(eventId);
        r.setScore(score);
        r.setComment(comment);
        r.setRatedAt(ratedAt.toString());
        return r;
    }
}
