package com.tabish.leettrack.service;

import com.tabish.leettrack.model.Submission;

import java.util.List;

public class DashboardService {

    private final SubmissionService submissionService;
    private final UserService userService;

    public DashboardService(SubmissionService submissionService,
                            UserService userService) {
        this.submissionService = submissionService;
        this.userService = userService;
    }

    /**
     * Returns a paginated list of all submissions for a user, newest first.
     */
    public List<Submission> getSubmissions(String userName, int page, int size) {

        // Validate user exists
        userService.getUserOrThrow(userName);

        return submissionService.getAllSubmissions(userName, page, size);
    }
}
