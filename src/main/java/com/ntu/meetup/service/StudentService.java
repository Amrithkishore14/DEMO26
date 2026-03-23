package com.ntu.meetup.service;

import com.mongodb.MongoWriteException;
import com.ntu.meetup.dao.StudentDAO;
import com.ntu.meetup.exception.StudentNotFoundException;
import com.ntu.meetup.model.Student;
import com.ntu.meetup.util.PasswordHasher;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.UUID;

public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    public Student registerStudent(String name, String email, String password) {
        validateRegistrationInputs(name, email, password);

        String hashedPassword = PasswordHasher.hash(password);
        Student student = new Student(
                UUID.randomUUID().toString(),
                name.trim(),
                email.trim().toLowerCase(),
                hashedPassword,
                Instant.now().toString());

        try {
            studentDAO.insertStudent(student);
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                throw new RuntimeException("EMAIL_CONFLICT:" + email);
            }
            throw e;
        }

        log.info("New student registered: studentId={}", student.getStudentId());
        return student;
    }

    // creates the default admin account on first startup — skips if one already exists
    public Student registerAdmin(String name, String email, String password) {
        if (studentDAO.adminExists()) {
            log.info("Admin already exists — skipping default admin seed");
            return null;
        }

        String hashedPassword = PasswordHasher.hash(password);
        Student admin = new Student(
                UUID.randomUUID().toString(),
                name.trim(),
                email.trim().toLowerCase(),
                hashedPassword,
                Instant.now().toString(),
                true);

        try {
            studentDAO.insertStudent(admin);
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                log.info("Default admin email already registered — skipping seed");
                return null;
            }
            throw e;
        }

        log.info("Default admin account created: studentId={}", admin.getStudentId());
        return admin;
    }

    public Document authenticateAndCreateSession(String email, String password) {
        Student student = studentDAO.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new StudentNotFoundException(
                        "No account found for email: " + email));

        if (!PasswordHasher.matches(password, student.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token   = UUID.randomUUID().toString();
        Instant now    = Instant.now();
        Instant expiry = now.plusSeconds(86_400); // 24 hours

        com.ntu.meetup.util.MongoConnectionManager.getInstance()
                .getDatabase()
                .getCollection("sessions")
                .insertOne(new Document()
                        .append("token",     token)
                        .append("studentId", student.getStudentId())
                        .append("createdAt", now.toString())
                        .append("expiresAt", java.util.Date.from(expiry)));

        log.info("Session created for studentId={}", student.getStudentId());

        return new Document()
                .append("token",     token)
                .append("studentId", student.getStudentId())
                .append("name",      student.getName())
                .append("isAdmin",   student.isAdmin());
    }

    public Student fetchStudentProfile(String studentId) {
        return studentDAO.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student with ID " + studentId + " does not exist"));
    }

    private void validateRegistrationInputs(String name, String email, String password) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
