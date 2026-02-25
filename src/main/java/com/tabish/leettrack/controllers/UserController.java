package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.tabish.leettrack.model.RegisterStatus;
import com.tabish.leettrack.service.UserService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class UserController implements HttpHandler {

    private final UserService userService;
    private final ObjectMapper mapper = new ObjectMapper();

    public UserController(UserService userService) {
        this.userService = userService;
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

            RegisterStatus status =
                    userService.registerUser(userName);

            String response;

            switch (status) {

                case CREATED:
                    response = "{\"status\":\"success\",\"message\":\"User registered\"}";
                    break;

                case ALREADY_EXISTS:
                    response = "{\"status\":\"error\",\"message\":\"User already registered\"}";
                    break;

                case INVALID_USERNAME:
                    response = "{\"status\":\"error\",\"message\":\"Invalid LeetCode username\"}";
                    break;

                default:
                    response = "{\"status\":\"error\",\"message\":\"Unknown error\"}";
            }

            sendResponse(exchange,200,response);

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500,
                    "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response)
            throws IOException {

        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode,
                response.getBytes(StandardCharsets.UTF_8).length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }
}