package com.tabish.leettrack.routes;

import com.sun.net.httpserver.HttpServer;
import com.tabish.leettrack.controllers.*;
import com.tabish.leettrack.service.*;

public class AppRoutes {

    public static void registerRoutes(
            HttpServer server,
            UserService userService,
            SubmissionService submissionService,
            DashboardService dashboardService,
            RevisionService revisionService
    ) {

        server.createContext("/health", new HealthController());

        server.createContext("/users/register",
                new UserController(userService));

        server.createContext("/users/sync",
                new SyncController(submissionService));

        server.createContext("/dashboard",
                new DashboardController(dashboardService));

        server.createContext("/revision",
                new RevisionController(revisionService));
    }
}