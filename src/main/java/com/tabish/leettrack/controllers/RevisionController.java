package com.tabish.leettrack.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.tabish.leettrack.model.ApiResponse;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.service.RevisionService;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class RevisionController extends BaseController {

    private final RevisionService revisionService;

    public RevisionController(RevisionService revisionService) {
        this.revisionService = revisionService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!requirePost(exchange)) return;

        try {
            JsonNode body = parseRequestBody(exchange);

            if (body == null
                    || body.get("userName") == null
                    || body.get("startDate") == null
                    || body.get("endDate") == null) {

                sendJsonResponse(exchange, 400,
                        ApiResponse.error("userName, startDate and endDate are required"));
                return;
            }

            String userName = body.get("userName").asText();
            String startStr = body.get("startDate").asText();
            String endStr = body.get("endDate").asText();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(startStr);
            Date end = sdf.parse(endStr);

            int page = body.has("page") ? body.get("page").asInt(1) : 1;
            int size = body.has("size") ? body.get("size").asInt(20) : 20;

            List<Submission> result =
                    revisionService.getRevisionQuestion(userName, start, end, page, size);

            sendJsonResponse(exchange, 200,
                    ApiResponse.success("Revision problems retrieved", result));

        } catch (Exception e) {
            sendJsonResponse(exchange, 500,
                    ApiResponse.error("Internal server error"));
        }
    }
}