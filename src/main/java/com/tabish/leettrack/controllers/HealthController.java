package com.tabish.leettrack.controllers;

import com.sun.net.httpserver.HttpExchange;
import com.tabish.leettrack.model.ApiResponse;

import java.io.IOException;

public class HealthController extends BaseController {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!requireGet(exchange)) return;

        sendJsonResponse(exchange, 200, ApiResponse.success("UP"));
    }
}