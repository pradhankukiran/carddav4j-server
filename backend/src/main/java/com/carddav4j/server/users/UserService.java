package com.carddav4j.server.users;

import java.time.Clock;
import java.time.Instant;
import java.util.regex.Pattern;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,64}$");
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public AppUser createUser(String username, String displayName, String password) {
        String normalizedUsername = normalizeUsername(username);
        String normalizedDisplayName = normalizeDisplayName(displayName, normalizedUsername);
        validatePassword(password);

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateUserException(normalizedUsername);
        }

        AppUser user = new AppUser(
                normalizedUsername,
                normalizedDisplayName,
                passwordEncoder.encode(password),
                Instant.now(clock)
        );

        return userRepository.save(user);
    }

    public AppUser getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = getUser(username);
        return User.withUsername(user.username())
                .password(user.passwordHash())
                .roles("USER")
                .build();
    }

    private String normalizeUsername(String username) {
        String normalizedUsername = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(normalizedUsername).matches()) {
            throw new IllegalArgumentException("Username must be 3-64 letters, numbers, dots, underscores, or hyphens");
        }
        return normalizedUsername;
    }

    private String normalizeDisplayName(String displayName, String username) {
        String normalizedDisplayName = displayName == null ? "" : displayName.trim();
        return normalizedDisplayName.isBlank() ? username : normalizedDisplayName;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
