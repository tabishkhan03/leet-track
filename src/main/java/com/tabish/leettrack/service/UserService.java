package com.tabish.leettrack.service;

import com.tabish.leettrack.client.LeetCodeApiClient;
import com.tabish.leettrack.model.RegisterStatus;
import com.tabish.leettrack.model.User;
import com.tabish.leettrack.repository.UserRepository;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class UserService {

    private final UserRepository userRepository;
    private final LeetCodeApiClient leetCodeApiClient;

    // Set after construction to break circular dependency with SubmissionService
    private SubmissionService submissionService;

    public UserService(UserRepository userRepository, LeetCodeApiClient leetCodeApiClient) {
        this.userRepository = userRepository;
        this.leetCodeApiClient = leetCodeApiClient;
    }

    public void setSubmissionService(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    public RegisterStatus registerUser(String userName) throws IOException, InterruptedException {

        User existingUser = userRepository.findByUserName(userName);

        if (existingUser != null) {
            return RegisterStatus.ALREADY_EXISTS;
        }

        boolean isValid = leetCodeApiClient.validateUser(userName);

        if (!isValid) {
            return RegisterStatus.INVALID_USERNAME;
        }

        User newUser = new User();
        newUser.setId(userName);
        newUser.setIsActive(true);
        newUser.setCreatedAt(new Date());

        userRepository.saveUser(newUser);

        // Trigger initial sync after registration
        submissionService.syncSubmissions(userName);

        return RegisterStatus.CREATED;
    }

    /**
     * Looks up a user by username. Throws if not found.
     */
    public User getUserOrThrow(String userName) {
        User user = userRepository.findByUserName(userName);
        if (user == null) {
            throw new RuntimeException("User not registered");
        }
        return user;
    }

    /**
     * Returns all users with isActive = true.
     */
    public List<User> getAllActiveUsers() {
        return userRepository.getAllActiveUsers();
    }

    /**
     * Updates the lastSyncedAt timestamp for a user.
     */
    public void updateLastSyncedAt(String userName, Date date) {
        userRepository.updateLastSyncedAt(userName, date);
    }
}
