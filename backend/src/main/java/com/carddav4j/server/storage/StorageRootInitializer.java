package com.carddav4j.server.storage;

import java.io.IOException;
import java.nio.file.Files;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StorageRootInitializer implements ApplicationRunner {

    private final StoragePaths storagePaths;

    public StorageRootInitializer(StoragePaths storagePaths) {
        this.storagePaths = storagePaths;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Files.createDirectories(storagePaths.usersRoot());
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to create storage root", exception);
        }
    }
}
