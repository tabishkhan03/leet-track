package com.tabish.leettrack.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tabish.leettrack.model.RegisterStatus;
import com.tabish.leettrack.model.User;
import com.tabish.leettrack.repository.UserRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Date;

public class UserService {

    UserRepository userRepository;
    SubmissionService submissionService;

    public UserService(UserRepository userRepository, SubmissionService submissionService) {
        this.userRepository = userRepository;
        this.submissionService = submissionService;
    }

    public RegisterStatus registerUser(String userName) throws IOException, InterruptedException {
        System.out.println("register user fucntion "+userName);
        User existingUser = userRepository.findByUserName(userName);
        System.out.println("existing user "+existingUser);

        if (existingUser != null) {
            return RegisterStatus.ALREADY_EXISTS;
        }
        System.out.println("existing user "+existingUser);

        boolean isValid = validateLeetCodeUser(userName);
        System.out.println("Valid Leetcode user "+isValid);

        if (!isValid) {
            return RegisterStatus.INVALID_USERNAME;
        }

        User newUser = new User();
        newUser.setId(userName);
        newUser.setIsActive(true);
        newUser.setCreatedAt(new Date());

        userRepository.saveUser(newUser);

        submissionService.syncSubmissions(userName);

        return RegisterStatus.CREATED;
    }

    private boolean validateLeetCodeUser(String userName) throws IOException, InterruptedException {

        String url = "https://leetcode.com/graphql";

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        ObjectNode rootNode = mapper.createObjectNode();

        rootNode.put("query", "query getUser($username: String!) { " + "matchedUser(username: $username) { username } }");

        ObjectNode variables = mapper.createObjectNode();
        variables.put("username", userName);

        rootNode.set("variables", variables);

        String requestBody = mapper.writeValueAsString(rootNode);

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type", "application/json").header("Referer", "https://leetcode.com").header("User-Agent", "Mozilla/5.0").POST(HttpRequest.BodyPublishers.ofString(requestBody)).build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode root = mapper.readTree(response.body());

        JsonNode matchedUser = root.path("data").path("matchedUser");

        return !matchedUser.isMissingNode() && !matchedUser.isNull();
    }
}
