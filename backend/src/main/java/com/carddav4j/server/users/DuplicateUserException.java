package com.carddav4j.server.users;

public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String username) {
        super("User already exists: " + username);
    }
}
