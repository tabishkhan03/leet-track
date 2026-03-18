package com.tabish.leettrack.service;

import com.tabish.leettrack.model.Submission;

import java.util.Date;
import java.util.List;

public class RevisionService {

    private final SubmissionService submissionService;
    private final UserService userService;

    public RevisionService(SubmissionService submissionService,
                           UserService userService) {
        this.submissionService = submissionService;
        this.userService = userService;
    }

    /**
     * Returns unique problems solved within a date range, paginated.
     */
    public List<Submission> getRevisionQuestion(
            String userName,
            Date start,
            Date end,
            int page,
            int size) {

        // Validate user exists
        userService.getUserOrThrow(userName);

        return submissionService.getUniqueProblemsInRange(userName, start, end, page, size);
    }
}
