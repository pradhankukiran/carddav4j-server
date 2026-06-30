package com.carddav4j.server.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTests {

    private UserService userService;
    private InMemoryUserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(
                userRepository,
                passwordEncoder,
                Clock.fixed(Instant.parse("2026-06-30T00:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void createsUserWithHashedPassword() {
        AppUser user = userService.createUser("alice", "Alice Example", "password123");

        assertThat(user.username()).isEqualTo("alice");
        assertThat(user.displayName()).isEqualTo("Alice Example");
        assertThat(user.createdAt()).isEqualTo(Instant.parse("2026-06-30T00:00:00Z"));
        assertThat(user.passwordHash()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", user.passwordHash())).isTrue();
    }

    @Test
    void rejectsDuplicateUsername() {
        userService.createUser("alice", "Alice Example", "password123");

        assertThatThrownBy(() -> userService.createUser("alice", "Alice Again", "password123"))
                .isInstanceOf(DuplicateUserException.class);
    }

    @Test
    void rejectsInvalidUsername() {
        assertThatThrownBy(() -> userService.createUser("../alice", "Alice Example", "password123"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsShortPassword() {
        assertThatThrownBy(() -> userService.createUser("alice", "Alice Example", "short"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static class InMemoryUserRepository implements UserRepository {

        private final java.util.Map<String, AppUser> users = new java.util.HashMap<>();

        @Override
        public java.util.Optional<AppUser> findByUsername(String username) {
            return java.util.Optional.ofNullable(users.get(username));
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
