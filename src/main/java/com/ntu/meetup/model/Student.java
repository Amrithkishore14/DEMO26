package com.ntu.meetup.model;

import org.bson.Document;
import org.json.JSONObject;

public class Student {

    private String studentId;
    private String name;
    private String email;
    private String passwordHash;
    private String registeredAt;
    private boolean isAdmin;

    public Student() {}

    public Student(String studentId, String name, String email,
                   String passwordHash, String registeredAt) {
        this.studentId    = studentId;
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.registeredAt = registeredAt;
        this.isAdmin      = false;
    }

    public Student(String studentId, String name, String email,
                   String passwordHash, String registeredAt, boolean isAdmin) {
        this.studentId    = studentId;
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.registeredAt = registeredAt;
        this.isAdmin      = isAdmin;
    }

    // convert to MongoDB document for saving
    public Document toDocument() {
        return new Document()
                .append("studentId",    studentId)
                .append("name",         name)
                .append("email",        email)
                .append("passwordHash", passwordHash)
                .append("registeredAt", registeredAt)
                .append("isAdmin",      isAdmin);
    }

    // rebuild from a MongoDB document
    public static Student fromDocument(Document doc) {
        return new Student(
                doc.getString("studentId"),
                doc.getString("name"),
                doc.getString("email"),
                doc.getString("passwordHash"),
                doc.getString("registeredAt"),
                Boolean.TRUE.equals(doc.getBoolean("isAdmin")));
    }

    // passwordHash is deliberately excluded so it never leaks into API responses
    public JSONObject toJson() {
        return new JSONObject()
                .put("studentId",    studentId)
                .put("name",         name)
                .put("email",        email)
                .put("registeredAt", registeredAt)
                .put("isAdmin",      isAdmin);
    }

    public String getStudentId()    { return studentId; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRegisteredAt() { return registeredAt; }
    public boolean isAdmin()        { return isAdmin; }

    public void setStudentId(String studentId)       { this.studentId    = studentId; }
    public void setName(String name)                 { this.name         = name; }
    public void setEmail(String email)               { this.email        = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public void setAdmin(boolean admin)              { this.isAdmin      = admin; }
}
