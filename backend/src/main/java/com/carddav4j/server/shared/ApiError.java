package com.carddav4j.server.shared;

public record ApiError(
        String code,
        String message,
        int status
) {
}
