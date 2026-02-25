package com.tabish.leettrack.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.model.User;
import com.tabish.leettrack.repository.UserRepository;
import com.tabish.leettrack.repository.SubmissionRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static java.lang.Long.parseLong;

public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    public SubmissionService(SubmissionRepository submissionRepository, UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
    }

    public void syncSubmissions(String userName) throws IOException, InterruptedException {
        User user = userRepository.findByUserName(userName);
        if (user == null) {
            throw new RuntimeException("User not registered");
        }
        Date lastSyncedAt = user.getLastSyncedAt();
        Date newestTimestamp = lastSyncedAt;
        List<Submission> apiSubmission = getAcceptedSubmissions(userName);

        for (Submission sub : apiSubmission) {
            if (lastSyncedAt == null || sub.getTimestamp().after(lastSyncedAt)) {
                if (newestTimestamp == null) {
                    newestTimestamp = sub.getTimestamp();
                } else if (sub.getTimestamp().after(newestTimestamp)) {
                    newestTimestamp = sub.getTimestamp();
                }
                submissionRepository.saveSubmission(sub);
            }
        }
        System.out.println("LastSyncedAt: " + lastSyncedAt);
        System.out.println("API Size: " + apiSubmission.size());
        if (newestTimestamp != null && (lastSyncedAt == null || newestTimestamp.after(lastSyncedAt)))
            userRepository.updateLastSyncedAt(userName, newestTimestamp);

    }

    private List<Submission> getAcceptedSubmissions(String userName) throws IOException, InterruptedException {

        String url = "https://leetcode.com/graphql";
        HttpClient client = HttpClient.newHttpClient();
//        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).headers("Content-Type","Referer").POST(HttpRequest.BodyPublisher bodyPubliser).build();
        HttpResponse<String> response = null;
        List<Submission> submissions = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode rootNode = mapper.createObjectNode();

        rootNode.put("query", "query recentAcSubmissions($username: String!) { recentAcSubmissionList(username: $username) { id title titleSlug timestamp lang}}");

        ObjectNode variables = mapper.createObjectNode();
        variables.put("username", userName);

        rootNode.set("variables", variables);

        String requestBody = mapper.writeValueAsString(rootNode);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type", "application/json").header("Referer", "https://leetcode.com").header("User-Agent", "Mozilla/5.0").POST(HttpRequest.BodyPublishers.ofString(requestBody)).build();

        response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.out.println(response.body());
            return submissions;
        }

        JsonNode root = mapper.readTree(response.body());
        if (root.has("errors")) {
            System.out.println(root.get("errors"));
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
                long timeStamp = parseLong(n.path("timestamp").asText()) * 1000;
                submission.setTimestamp(new Date(timeStamp));
                submissions.add(submission);
            }
        }

        System.out.println("Get Accepted submission api response list: " + submissions.size());
        return submissions;
    }

    public List<Submission> getAllSubmissions(
            String userName,
            int page,
            int size) {

        User user = userRepository.findByUserName(userName);

        if (user == null) {
            throw new RuntimeException("User not registered");
        }

        return submissionRepository.findAllSubmissionsByUser(userName, page, size);
    }

}
