package com.booklibrary.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "booklibrary.rate-limit")
public record RateLimitProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("120") int requestsPerMinute
) {
    public RateLimitProperties {
        if (requestsPerMinute < 1) {
            throw new IllegalArgumentException("booklibrary.rate-limit.requests-per-minute must be at least 1");
        }
    }
}
