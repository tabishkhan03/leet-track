package com.tabish.leettrack.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.tabish.leettrack.model.Submission;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class SubmissionRepository {

    private final MongoCollection<Document> collection;

    public SubmissionRepository(MongoDatabase database) {
        this.collection = database.getCollection("submissions");
        createIndexes();
    }
    private void createIndexes() {

        // Unique solve event
        collection.createIndex(
                new Document("userName",1)
                        .append("titleSlug", 1)
                        .append("timestamp", 1),
                new IndexOptions().unique(true)
        );

        // For fast revision queries
        collection.createIndex(new Document("userName",1).append("timestamp", 1));
    }

    //  Inserting the submissions into the database
    public void saveSubmission(Submission submission) {

        Document doc = new Document("userName", submission.getUserName())
                .append("title", submission.getTitle())
                .append("titleSlug", submission.getTitleSlug())
                .append("timestamp", submission.getTimestamp())
                .append("language", submission.getLanguage());

        collection.insertOne(doc);
    }

    //  getting problem details solved between the date range
    public List<Submission> findBetween(String userName, Date start, Date end) {

        List<Submission> results = new ArrayList<>();

        for (Document doc : collection.find(
                and(
                        eq("userName", userName),
                        gte("timestamp", start),
                        lte("timestamp", end)
                )
        )) {

            Submission submission = new Submission();
            submission.setId(doc.getObjectId("_id"));
            submission.setUserName(doc.getString("userName"));
            submission.setTitle(doc.getString("title"));
            submission.setTitleSlug(doc.getString("titleSlug"));
            submission.setTimestamp(doc.getDate("timestamp"));
            submission.setLanguage(doc.getString("language"));

            results.add(submission);
        }

        return results;
    }

    public List<Submission> findUniqueProblemsInRange(
            String userName,
            Date start,
            Date end,
            int page,
            int size) {

        List<Submission> results = new ArrayList<>();

        int skip = (page - 1) * size;

        List<Document> pipeline = List.of(
                new Document("$match",
                        new Document("userName", userName)
                                .append("timestamp",
                                        new Document("$gte", start)
                                                .append("$lte", end)
                                )
                ),
                new Document("$sort", new Document("timestamp", 1)),
                new Document("$group",
                        new Document("_id", "$titleSlug")
                                .append("doc", new Document("$first", "$$ROOT"))
                ),
                new Document("$replaceRoot",
                        new Document("newRoot", "$doc")
                ),
                new Document("$sort", new Document("timestamp", 1)),
                new Document("$skip", skip),
                new Document("$limit", size)
        );

        for (Document doc : collection.aggregate(pipeline)) {

            Submission submission = new Submission();
            submission.setId(doc.getObjectId("_id"));
            submission.setUserName(doc.getString("userName"));
            submission.setTitle(doc.getString("title"));
            submission.setTitleSlug(doc.getString("titleSlug"));
            submission.setTimestamp(doc.getDate("timestamp"));
            submission.setLanguage(doc.getString("language"));

            results.add(submission);
        }

        return results;
    }

    public List<Submission> findAllSubmissionsByUser(
            String userName,
            int page,
            int size) {

        List<Submission> results = new ArrayList<>();

        int skip = (page - 1) * size;

        for (Document doc : collection.find(eq("userName", userName))
                .sort(new Document("timestamp", -1))
                .skip(skip)
                .limit(size)) {

            Submission submission = new Submission();
            submission.setId(doc.getObjectId("_id"));
            submission.setUserName(doc.getString("userName"));
            submission.setTitle(doc.getString("title"));
            submission.setTitleSlug(doc.getString("titleSlug"));
            submission.setTimestamp(doc.getDate("timestamp"));
            submission.setLanguage(doc.getString("language"));

            results.add(submission);
        }

        return results;
    }

    public long countByUser(String userName) {
        return collection.countDocuments(eq("userName", userName));
    }
}