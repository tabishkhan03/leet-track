package com.tabish.leettrack.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tabish.leettrack.model.Submission;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Shared HTTP client for all LeetCode GraphQL API interactions.
 * Holds a single HttpClient instance to avoid recreating connections.
 */
public class LeetCodeApiClient {

    private static final String LEETCODE_GRAPHQL_URL = "https://leetcode.com/graphql";

    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public LeetCodeApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();
    }

    /**
     * Validates whether a LeetCode username exists.
     */
    public boolean validateUser(String userName) throws IOException, InterruptedException {

        ObjectNode rootNode = mapper.createObjectNode();
        rootNode.put("query",
                "query getUser($username: String!) { matchedUser(username: $username) { username } }");

        ObjectNode variables = mapper.createObjectNode();
        variables.put("username", userName);
        rootNode.set("variables", variables);

        String requestBody = mapper.writeValueAsString(rootNode);

        HttpRequest request = buildPostRequest(requestBody);

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode root = mapper.readTree(response.body());
        JsonNode matchedUser = root.path("data").path("matchedUser");

        return !matchedUser.isMissingNode() && !matchedUser.isNull();
    }

    /**
     * Fetches the recent accepted submissions for a LeetCode user.
     * The LeetCode API returns at most 20 submissions.
     */
    public List<Submission> fetchRecentSubmissions(String userName) throws IOException, InterruptedException {

        List<Submission> submissions = new ArrayList<>();

        ObjectNode rootNode = mapper.createObjectNode();
        rootNode.put("query",
                "query recentAcSubmissions($username: String!) { " +
                        "recentAcSubmissionList(username: $username) " +
                        "{ id title titleSlug timestamp lang } }");

        ObjectNode variables = mapper.createObjectNode();
        variables.put("username", userName);
        rootNode.set("variables", variables);

        String requestBody = mapper.writeValueAsString(rootNode);

        HttpRequest request = buildPostRequest(requestBody);

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("LeetCode API returned status " + response.statusCode()
                    + ": " + response.body());
            return submissions;
        }

        JsonNode root = mapper.readTree(response.body());

        if (root.has("errors")) {
            System.err.println("LeetCode API errors: " + root.get("errors"));
            return submissions;
        }

        JsonNode submissionArray = root.path("data").path("recentAcSubmissionList");

        if (submissionArray.isArray()) {
            for (JsonNode n : submissionArray) {
                Submission submission = new Submission();
                submission.setUserName(userName);
                submission.setTitle(n.path("title").asText());
                submission.setTitleSlug(n.path("titleSlug").asText());
                submission.setLanguage(n.path("lang").asText());

                long epochMillis = Long.parseLong(n.path("timestamp").asText()) * 1000;
                submission.setTimestamp(new Date(epochMillis));

                submissions.add(submission);
            }
        }

        return submissions;
    }

    private HttpRequest buildPostRequest(String body) {
        return HttpRequest.newBuilder()
                .uri(URI.create(LEETCODE_GRAPHQL_URL))
                .header("Content-Type", "application/json")
                .header("Referer", "https://leetcode.com")
                .header("User-Agent", "Mozilla/5.0")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }
}
