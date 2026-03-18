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
     * Sets CORS headers on the response to allow cross-origin requests
     * from the frontend dev server.
     */
    protected void setCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Accept");
    }

    /**
     * Handles CORS preflight (OPTIONS) requests.
     * Returns true if the request was an OPTIONS request (and was handled).
     */
    protected boolean handleCorsPreflightIfNeeded(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            setCorsHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    /**
     * Serializes any object to JSON and writes it as the HTTP response.
     */
    protected void sendJsonResponse(HttpExchange exchange, int statusCode, Object body)
            throws IOException {

        String json = mapper.writeValueAsString(body);

        setCorsHeaders(exchange);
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
     * Also handles CORS preflight if the request is OPTIONS.
     */
    protected boolean requirePost(HttpExchange exchange) throws IOException {
        if (handleCorsPreflightIfNeeded(exchange)) return false;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJsonResponse(exchange, 405, ApiResponse.error("Method Not Allowed"));
            return false;
        }
        return true;
    }

    /**
     * Checks if the request method is GET.
     * If not, sends a 405 response and returns false.
     * Also handles CORS preflight if the request is OPTIONS.
     */
    protected boolean requireGet(HttpExchange exchange) throws IOException {
        if (handleCorsPreflightIfNeeded(exchange)) return false;
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJsonResponse(exchange, 405, ApiResponse.error("Method Not Allowed"));
            return false;
        }
        return true;
    }
}

