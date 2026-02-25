package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.service.SubmissionService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class DashboardController implements HttpHandler {

    private final SubmissionService submissionService;
    private final ObjectMapper mapper = new ObjectMapper();

    public DashboardController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"status\":\"error\",\"message\":\"Method Not Allowed\"}");
            return;
        }

        try (InputStream is = exchange.getRequestBody()) {

            JsonNode body = mapper.readTree(is);

            if (body == null || body.get("userName") == null) {
                sendResponse(exchange, 400,
                        "{\"status\":\"error\",\"message\":\"userName is required\"}");
                return;
            }

            String userName = body.get("userName").asText();
            int page = body.get("page").asInt();
            int size = body.get("size").asInt();

            List<Submission> result =
                    submissionService.getAllSubmissions(userName, page, size);

            String json = mapper.writeValueAsString(result);

            sendResponse(exchange, 200, json);

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private void sendResponse(HttpExchange exchange,
                              int statusCode,
                              String response) throws IOException {

        exchange.getResponseHeaders()
                .add("Content-Type", "application/json");

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}