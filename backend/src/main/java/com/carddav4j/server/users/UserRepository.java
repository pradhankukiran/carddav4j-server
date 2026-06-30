package com.carddav4j.server.users;

import java.util.Optional;

public interface UserRepository {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    AppUser save(AppUser user);
}
