package com.tabish.leettrack.repository;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class RevisionRepository {
    private final MongoCollection<Document> collection;

    public RevisionRepository(MongoCollection<Document> collection){
        this.collection=collection;
    }
}
