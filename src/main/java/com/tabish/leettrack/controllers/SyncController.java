package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.tabish.leettrack.model.ApiResponse;
import com.tabish.leettrack.service.SubmissionService;

import java.io.IOException;

public class SyncController extends BaseController {

    private final SubmissionService submissionService;

    public SyncController(SubmissionService submissionService) {
        this.submissionService = submissionService;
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

            submissionService.syncSubmissions(userName);

            sendJsonResponse(exchange, 200,
                    ApiResponse.success("Manual sync completed"));

        } catch (Exception e) {
            sendJsonResponse(exchange, 500,
                    ApiResponse.error("Internal server error"));
        }
    }
}