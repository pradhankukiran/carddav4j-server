package com.carddav4j.server.users;

import com.carddav4j.server.config.AppProperties;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class FileUserRepository implements UserRepository {

    private static final TypeReference<List<AppUser>> USER_LIST_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;
    private final Path usersFile;

    public FileUserRepository(ObjectMapper objectMapper, AppProperties appProperties) {
        this.objectMapper = objectMapper;
        this.usersFile = Path.of(appProperties.storagePath()).resolve("users.json").normalize();
    }

    @Override
    public synchronized Optional<AppUser> findByUsername(String username) {
        return readUsers().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }

    @Override
    public synchronized boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    @Override
    public synchronized AppUser save(AppUser user) {
        List<AppUser> users = new ArrayList<>(readUsers());
        users.removeIf(existing -> existing.username().equals(user.username()));
        users.add(user);
        users.sort(Comparator.comparing(AppUser::username));
        writeUsers(users);
        return user;
    }

    private List<AppUser> readUsers() {
        if (!Files.exists(usersFile)) {
            return List.of();
        }

        try {
            return objectMapper.readValue(usersFile.toFile(), USER_LIST_TYPE);
        } catch (RuntimeException exception) {
            throw new UserRepositoryException("Failed to read users file", exception);
        }
    }

    private void writeUsers(List<AppUser> users) {
        try {
            Files.createDirectories(usersFile.getParent());
            Path temporaryFile = Files.createTempFile(usersFile.getParent(), "users", ".json.tmp");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporaryFile.toFile(), users);
            Files.move(temporaryFile, usersFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) {
            throw new UserRepositoryException("Failed to write users file", exception);
        }
    }
}
