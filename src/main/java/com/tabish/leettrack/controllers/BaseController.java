package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.tabish.leettrack.model.ApiResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Base controller providing shared HTTP handling utilities.
 * All controllers extend this to avoid duplicating response/parsing logic.
 */
public abstract class BaseController implements HttpHandler {

    protected final ObjectMapper mapper = new ObjectMapper();

    /**
     * Serializes any object to JSON and writes it as the HTTP response.
     */
    protected void sendJsonResponse(HttpExchange exchange, int statusCode, Object body)
            throws IOException {

        String json = mapper.writeValueAsString(body);

        exchange.getResponseHeaders().add("Content-Type", "application/json");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    /**
     * Reads and parses the request body as JSON.
     */
    protected JsonNode parseRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return mapper.readTree(is);
        }
    }

    /**
     * Checks if the request method is POST.
     * If not, sends a 405 response and returns false.
     */
    protected boolean requirePost(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJsonResponse(exchange, 405, ApiResponse.error("Method Not Allowed"));
            return false;
        }
        return true;
    }

    /**
     * Checks if the request method is GET.
     * If not, sends a 405 response and returns false.
     */
    protected boolean requireGet(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJsonResponse(exchange, 405, ApiResponse.error("Method Not Allowed"));
            return false;
        }
        return true;
    }
}
