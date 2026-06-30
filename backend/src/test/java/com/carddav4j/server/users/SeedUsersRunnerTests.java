package com.carddav4j.server.users;

import static org.assertj.core.api.Assertions.assertThat;

import com.carddav4j.server.config.AppProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class SeedUsersRunnerTests {

    @Test
    void createsDemoUsersWhenEnabled() {
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        UserService userService = new UserService(
                userRepository,
                new BCryptPasswordEncoder(),
                Clock.fixed(Instant.parse("2026-06-30T00:00:00Z"), ZoneOffset.UTC)
        );
        SeedUsersRunner runner = new SeedUsersRunner(
                new AppProperties("http://localhost:8080", "http://localhost:3000", "unused", true),
                userService
        );

        runner.run(new DefaultApplicationArguments());
        runner.run(new DefaultApplicationArguments());

        assertThat(userRepository.findByUsername("alice")).isPresent();
        assertThat(userRepository.findByUsername("bob")).isPresent();
        assertThat(userRepository.users).hasSize(2);
    }

    @Test
    void skipsDemoUsersWhenDisabled() {
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        UserService userService = new UserService(
                userRepository,
                new BCryptPasswordEncoder(),
                Clock.fixed(Instant.parse("2026-06-30T00:00:00Z"), ZoneOffset.UTC)
        );
        SeedUsersRunner runner = new SeedUsersRunner(
                new AppProperties("http://localhost:8080", "http://localhost:3000", "unused", false),
                userService
        );

        runner.run(new DefaultApplicationArguments());

        assertThat(userRepository.users).isEmpty();
    }

    private static class InMemoryUserRepository implements UserRepository {

        private final Map<String, AppUser> users = new HashMap<>();

        @Override
        public Optional<AppUser> findByUsername(String username) {
            return Optional.ofNullable(users.get(username));
        }

        @Override
        public boolean existsByUsername(String username) {
            return users.containsKey(username);
        }

        @Override
        public AppUser save(AppUser user) {
            users.put(user.username(), user);
            return user;
        }
    }
}
