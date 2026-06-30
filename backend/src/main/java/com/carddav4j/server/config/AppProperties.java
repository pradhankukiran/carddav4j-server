package com.carddav4j.server.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @NotBlank String publicBaseUrl,
        @NotBlank String frontendOrigin,
        @NotBlank String storagePath,
        boolean seedUsers
) {
}
