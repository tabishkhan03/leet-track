package com.tabish.leettrack.scheduler;

import com.tabish.leettrack.model.User;
import com.tabish.leettrack.repository.UserRepository;
import com.tabish.leettrack.service.SubmissionService;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Scheduler {

    private final SubmissionService submissionService;
    private final UserRepository userRepository;

    private final ScheduledExecutorService scheduler= Executors.newScheduledThreadPool(1);

    public Scheduler(SubmissionService submissionService, UserRepository userRepository){
        this.submissionService=submissionService;
        this.userRepository=userRepository;
    }

    public void start() {

        scheduler.scheduleWithFixedDelay(
                () -> {
                    try {
                        System.out.println("Scheduler running...");

                        List<User> activeUsers =
                                userRepository.getAllActiveUsers();

                        if (activeUsers.isEmpty()) {
                            System.out.println("No active users found.");
                            return;
                        }

                        for (User user : activeUsers) {
                            try {
                                submissionService.syncSubmissions(user.getId());

                                // small delay to avoid rate limiting
                                Thread.sleep(1500);

                            } catch (Exception e) {
                                System.out.println("Failed to sync user: " + user.getId());
                                e.printStackTrace();
                            }
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                0,
                1,
                TimeUnit.HOURS
        );
    }

}
