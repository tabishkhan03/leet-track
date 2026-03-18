package com.tabish.leettrack.service;

import com.tabish.leettrack.client.LeetCodeApiClient;
import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.model.User;
import com.tabish.leettrack.repository.SubmissionRepository;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserService userService;
    private final LeetCodeApiClient leetCodeApiClient;

    public SubmissionService(SubmissionRepository submissionRepository,
                             UserService userService,
                             LeetCodeApiClient leetCodeApiClient) {
        this.submissionRepository = submissionRepository;
        this.userService = userService;
        this.leetCodeApiClient = leetCodeApiClient;
    }

    /**
     * Syncs the latest accepted submissions from LeetCode for the given user.
     * Compares against lastSyncedAt and only saves new ones.
     */
    public void syncSubmissions(String userName) throws IOException, InterruptedException {

        User user = userService.getUserOrThrow(userName);

        Date lastSyncedAt = user.getLastSyncedAt();
        Date newestTimestamp = lastSyncedAt;

        List<Submission> apiSubmissions = leetCodeApiClient.fetchRecentSubmissions(userName);

        for (Submission sub : apiSubmissions) {
            if (lastSyncedAt == null || sub.getTimestamp().after(lastSyncedAt)) {

                if (newestTimestamp == null || sub.getTimestamp().after(newestTimestamp)) {
                    newestTimestamp = sub.getTimestamp();
                }

                submissionRepository.saveSubmission(sub);
            }
        }

        if (newestTimestamp != null
                && (lastSyncedAt == null || newestTimestamp.after(lastSyncedAt))) {
            userService.updateLastSyncedAt(userName, newestTimestamp);
        }
    }

    /**
     * Returns paginated submissions for a user, sorted newest first.
     */
    public List<Submission> getAllSubmissions(String userName, int page, int size) {
        return submissionRepository.findAllSubmissionsByUser(userName, page, size);
    }

    /**
     * Returns unique problems solved within a date range, paginated.
     */
    public List<Submission> getUniqueProblemsInRange(
            String userName, Date start, Date end, int page, int size) {
        return submissionRepository.findUniqueProblemsInRange(userName, start, end, page, size);
    }
}
