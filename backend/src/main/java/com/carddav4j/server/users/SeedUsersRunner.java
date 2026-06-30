package com.carddav4j.server.users;

import com.carddav4j.server.config.AppProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedUsersRunner implements ApplicationRunner {

    private final AppProperties appProperties;
    private final UserService userService;

    public SeedUsersRunner(AppProperties appProperties, UserService userService) {
        this.appProperties = appProperties;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!appProperties.seedUsers()) {
            return;
        }

        createIfMissing("alice", "Alice Example", "password123");
        createIfMissing("bob", "Bob Example", "password123");
    }

    private void createIfMissing(String username, String displayName, String password) {
        try {
            userService.createUser(username, displayName, password);
        } catch (DuplicateUserException ignored) {
            // Seed users are intentionally idempotent for local restarts.
        }
    }
}
