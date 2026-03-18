package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.tabish.leettrack.model.ApiResponse;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.service.DashboardService;

import java.io.IOException;
import java.util.List;

public class DashboardController extends BaseController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!requirePost(exchange)) return;

        try {
            JsonNode body = parseRequestBody(exchange);

            if (body == null || body.get("userName") == null) {
                sendJsonResponse(exchange, 400,
                        ApiResponse.error("userName is required"));
                return;
            }

            String userName = body.get("userName").asText();

            int page = body.has("page") ? body.get("page").asInt(1) : 1;
            int size = body.has("size") ? body.get("size").asInt(20) : 20;

            List<Submission> result =
                    dashboardService.getSubmissions(userName, page, size);

            sendJsonResponse(exchange, 200,
                    ApiResponse.success("Submissions retrieved", result));

        } catch (Exception e) {
            sendJsonResponse(exchange, 500,
                    ApiResponse.error("Internal server error"));
        }
    }
}