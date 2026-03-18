package com.tabish.leettrack;

import com.mongodb.client.MongoDatabase;
import com.sun.net.httpserver.HttpServer;
import com.tabish.leettrack.client.LeetCodeApiClient;
import com.tabish.leettrack.config.MongoConfig;
import com.tabish.leettrack.repository.SubmissionRepository;
import com.tabish.leettrack.repository.UserRepository;
import com.tabish.leettrack.routes.AppRoutes;
import com.tabish.leettrack.scheduler.Scheduler;
import com.tabish.leettrack.service.*;

import io.github.cdimascio.dotenv.Dotenv;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) throws Exception {

        System.out.println("LeetTrack backend starting...");

        // Load config
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        String portEnv = dotenv.get("PORT");

        if (portEnv == null || portEnv.isBlank()) {
            throw new RuntimeException("PORT is not configured");
        }

        int serverPort = Integer.parseInt(portEnv);

        // Database
        MongoDatabase database = MongoConfig.getDatabase();

        // Repositories
        SubmissionRepository submissionRepository = new SubmissionRepository(database);
        UserRepository userRepository = new UserRepository(database);

        // Shared clients
        LeetCodeApiClient leetCodeApiClient = new LeetCodeApiClient();

        // Services — resolve circular dependency with setter
        UserService userService = new UserService(userRepository, leetCodeApiClient);

        SubmissionService submissionService =
                new SubmissionService(submissionRepository, userService, leetCodeApiClient);

        // Wire the circular dependency
        userService.setSubmissionService(submissionService);

        DashboardService dashboardService =
                new DashboardService(submissionService, userService);

        RevisionService revisionService =
                new RevisionService(submissionService, userService);

        // Start Scheduler
        Scheduler scheduler = new Scheduler(submissionService, userService);
        scheduler.start();

        // Start HTTP Server
        HttpServer server = HttpServer.create(new InetSocketAddress(serverPort), 0);

        AppRoutes.registerRoutes(
                server,
                userService,
                submissionService,
                dashboardService,
                revisionService
        );

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("Server running on port: " + serverPort);
    }
}