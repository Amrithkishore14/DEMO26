package com.ntu.meetup.dao;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.ntu.meetup.model.Student;
import com.ntu.meetup.util.MongoConnectionManager;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {

    private static final Logger log = LoggerFactory.getLogger(StudentDAO.class);
    private static final String COLLECTION_NAME = "students";

    private final MongoCollection<Document> collection;

    public StudentDAO() {
        MongoDatabase db = MongoConnectionManager.getInstance().getDatabase();
        this.collection  = db.getCollection(COLLECTION_NAME);
    }

    // throws MongoWriteException (code 11000) if email already exists
    public void insertStudent(Student student) {
        log.debug("Inserting student: email={}", student.getEmail());
        collection.insertOne(student.toDocument());
    }

    public Optional<Student> findByEmail(String email) {
        Document doc = collection.find(Filters.eq("email", email)).first();
        return Optional.ofNullable(doc).map(Student::fromDocument);
    }

    public Optional<Student> findById(String studentId) {
        Document doc = collection.find(Filters.eq("studentId", studentId)).first();
        return Optional.ofNullable(doc).map(Student::fromDocument);
    }

    public boolean emailExists(String email) {
        return collection.countDocuments(Filters.eq("email", email)) > 0;
    }

    public List<Student> findAll() {
        List<Student> result = new ArrayList<>();
        collection.find().forEach(doc -> result.add(Student.fromDocument(doc)));
        return result;
    }

    public boolean adminExists() {
        return collection.countDocuments(Filters.eq("isAdmin", true)) > 0;
    }
}
