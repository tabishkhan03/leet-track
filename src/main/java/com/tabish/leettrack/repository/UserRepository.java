package com.tabish.leettrack.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.FindIterable;
import com.tabish.leettrack.model.User;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

public class UserRepository {

    private final MongoCollection<Document> collection;

    public UserRepository(MongoDatabase database) {
        this.collection = database.getCollection("users");
    }

    public User findByUserName(String userName) {

        Document doc = collection.find(eq("_id", userName)).first();
        if (doc == null) {
            return null;
        }

        return mapDocumentToUser(doc);
    }

    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        FindIterable<Document> docs = collection.find();

        for (Document doc : docs) {
            users.add(mapDocumentToUser(doc));
        }

        return users;
    }

    public List<User> getAllActiveUsers() {

        List<User> users = new ArrayList<>();

        FindIterable<Document> docs = collection.find(eq("isActive", true));

        for (Document doc : docs) {
            users.add(mapDocumentToUser(doc));
        }

        return users;
    }

    public void saveUser(User user) {

        if (user.getCreatedAt() == null) {
            user.setCreatedAt(new Date());
        }

        if (user.isActive() == null) {
            user.setIsActive(true);
        }

        Document doc = new Document("_id", user.getId())
                .append("isActive", user.isActive())
                .append("createdAt", user.getCreatedAt())
                .append("lastSyncedAt", user.getLastSyncedAt());

        collection.insertOne(doc);
    }

    public void updateLastSyncedAt(String username, Date date) {

        collection.updateOne(
                eq("_id", username),
                set("lastSyncedAt", date)
        );
    }

    private User mapDocumentToUser(Document doc) {

        User user = new User();
        user.setId(doc.getString("_id"));
        user.setIsActive(doc.getBoolean("isActive", false));
        user.setCreatedAt(doc.getDate("createdAt"));
        user.setLastSyncedAt(doc.getDate("lastSyncedAt"));

        return user;
    }
}