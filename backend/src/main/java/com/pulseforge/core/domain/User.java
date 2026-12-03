package com.pulseforge.core.domain;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root representing an authenticated athlete/user.
 * Framework-agnostic; password hashing is handled via output port before construction.
 */
public final class User {

    public static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final String DEMO_USER_EMAIL = "demo@pulseforge.dev";

    private final UUID id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final Instant createdAt;

    private User(UUID id, String name, String email, String passwordHash, Instant createdAt) {
        this.id = id;
        this.name = name.trim();
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public static User create(String name, String email, String passwordHash) {
        validateName(name);
        validateEmail(email);
        validatePasswordHash(passwordHash);
        return new User(UUID.randomUUID(), name, email, passwordHash, Instant.now());
    }

    public static User reconstitute(UUID id, String name, String email, String passwordHash, Instant createdAt) {
        Objects.requireNonNull(id, "id must not be null");
        validateName(name);
        validateEmail(email);
        validatePasswordHash(passwordHash);
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        return new User(id, name, email, passwordHash, createdAt);
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new WorkoutValidationException("User name must not be blank");
        }
        if (name.trim().length() > 100) {
            throw new WorkoutValidationException("User name must not exceed 100 characters");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new WorkoutValidationException("Email must not be blank");
        }
        String normalized = normalizeEmail(email);
        int atIdx = normalized.indexOf('@');
        if (atIdx <= 0 || atIdx == normalized.length() - 1 || !normalized.substring(atIdx + 1).contains(".")) {
            throw new WorkoutValidationException("Invalid email address format");
        }
        if (normalized.length() > 150) {
            throw new WorkoutValidationException("Email must not exceed 150 characters");
        }
    }

    private static void validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new WorkoutValidationException("Password hash must not be blank");
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Instant getCreatedAt() { return createdAt; }
}
