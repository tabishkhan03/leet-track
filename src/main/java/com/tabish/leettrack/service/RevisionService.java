package com.tabish.leettrack.service;

import com.tabish.leettrack.model.Submission;
import com.tabish.leettrack.model.User;
import  com.tabish.leettrack.repository.SubmissionRepository;
import com.tabish.leettrack.repository.UserRepository;

import java.util.Date;
import java.util.List;

public class RevisionService {
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    public RevisionService(SubmissionRepository submissionRepository,
                           UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
    }

    public List<Submission> getRevisionQuestion(
            String userName,
            Date start,
            Date end,
            int page,
            int size) {

        User user = userRepository.findByUserName(userName);

        if (user == null) {
            throw new RuntimeException("User not registered");
        }

        return submissionRepository
                .findUniqueProblemsInRange(userName, start, end, page, size);
    }
}
