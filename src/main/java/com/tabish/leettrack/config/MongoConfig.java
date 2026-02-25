package com.tabish.leettrack.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import io.github.cdimascio.dotenv.Dotenv;

public class MongoConfig {

    private static final MongoClient mongoClient;
    private static final String DATABASE_NAME;

    static {

//        String uri = System.getenv("MONGO_URI");
//        String dbName = System.getenv("DB_NAME");

        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        String uri = dotenv.get("MONGO_URI");
        String dbName = dotenv.get("DB_NAME");

        if (uri == null || uri.isBlank()) {
            throw new RuntimeException("MONGO_URI is not configured");
        }

        if (dbName == null || dbName.isBlank()) {
            throw new RuntimeException("DB_NAME is not configured");
        }

        mongoClient = MongoClients.create(uri);
        DATABASE_NAME = dbName;
    }

    public static MongoDatabase getDatabase() {
        return mongoClient.getDatabase(DATABASE_NAME);
    }
}