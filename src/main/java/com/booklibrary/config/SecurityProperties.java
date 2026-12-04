package com.booklibrary.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Service accounts allowed to call the API.
 * Passwords must be stored encoded with an id prefix, e.g. {bcrypt}$2a$10$...
 * Supply them via environment variables or a secret store, never commit real values.
 */
@ConfigurationProperties(prefix = "booklibrary.security")
public record SecurityProperties(List<UserAccount> users) {

    public SecurityProperties {
        users = users == null ? List.of() : List.copyOf(users);
    }

    public record UserAccount(String username, String password, List<String> roles) {

        public UserAccount {
            roles = roles == null ? List.of() : List.copyOf(roles);
        }
    }
}
