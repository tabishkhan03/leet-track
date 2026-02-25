package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.service.RevisionService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class RevisionController implements HttpHandler {

    private final RevisionService revisionService;
    private final ObjectMapper mapper = new ObjectMapper();

    public RevisionController(RevisionService revisionService) {
        this.revisionService = revisionService;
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

            if (body == null ||
                    body.get("userName") == null ||
                    body.get("startDate") == null ||
                    body.get("endDate") == null) {

                sendResponse(exchange, 400,
                        "{\"status\":\"error\",\"message\":\"userName, startDate and endDate are required\"}");
                return;
            }

            String userName = body.get("userName").asText();
            String startStr = body.get("startDate").asText();
            String endStr = body.get("endDate").asText();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            Date start = sdf.parse(startStr);
            Date end = sdf.parse(endStr);
            int page = body.get("page").asInt();
            int size = body.get("size").asInt();

            List<Submission> result =
                    revisionService.getRevisionQuestion(userName, start, end, page, size);

            String jsonResponse = mapper.writeValueAsString(result);

            sendResponse(exchange, 200, jsonResponse);

        } catch (Exception e) {
            e.printStackTrace();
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