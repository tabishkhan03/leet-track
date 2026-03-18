package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.tabish.leettrack.model.ApiResponse;
import com.tabish.leettrack.model.RegisterStatus;
import com.tabish.leettrack.service.UserService;

import java.io.IOException;

public class UserController extends BaseController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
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

            RegisterStatus status = userService.registerUser(userName);

            switch (status) {
                case CREATED:
                    sendJsonResponse(exchange, 201,
                            ApiResponse.success("User registered"));
                    break;

                case ALREADY_EXISTS:
                    sendJsonResponse(exchange, 409,
                            ApiResponse.error("User already registered"));
                    break;

                case INVALID_USERNAME:
                    sendJsonResponse(exchange, 400,
                            ApiResponse.error("Invalid LeetCode username"));
                    break;

                default:
                    sendJsonResponse(exchange, 500,
                            ApiResponse.error("Unknown error"));
            }

        } catch (Exception e) {
            sendJsonResponse(exchange, 500,
                    ApiResponse.error("Internal server error"));
        }
    }
}