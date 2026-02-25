package com.tabish.leettrack;

import com.mongodb.client.MongoDatabase;
import com.tabish.leettrack.config.MongoConfig;
import com.tabish.leettrack.repository.*;
import com.tabish.leettrack.scheduler.Scheduler;
import com.tabish.leettrack.service.*;
import com.tabish.leettrack.routes.AppRoutes;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

import io.github.cdimascio.dotenv.Dotenv;

public class Main {

    public static void main(String[] args) throws Exception {

        System.out.println("LeetTrack backend starting...");

        //  Database
        MongoDatabase database = MongoConfig.getDatabase();

        //  Repositories
        SubmissionRepository submissionRepository =
                new SubmissionRepository(database);

        UserRepository userRepository =
                new UserRepository(database);

        //  Services
        SubmissionService submissionService =
                new SubmissionService(submissionRepository, userRepository);

        UserService userService =
                new UserService(userRepository, submissionService);

        RevisionService revisionService =
                new RevisionService(submissionRepository, userRepository);

        //  Start Scheduler
        Scheduler scheduler =
                new Scheduler(submissionService, userRepository);

        scheduler.start();

        //  Start HTTP Server
//        String portEnv = System.getenv("PORT");
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        String portEnv =dotenv.get("PORT");

        if (portEnv == null || portEnv.isBlank()) {
            throw new RuntimeException("PORT is not configured");
        }

        int serverPort = Integer.parseInt(portEnv);

        HttpServer server =
                HttpServer.create(new InetSocketAddress(serverPort), 0);

        AppRoutes.registerRoutes(
                server,
                submissionService,
                userService,
                revisionService
        );

        server.setExecutor(null);
        server.start();

        System.out.println("Server running on port: " + serverPort);
    }
}