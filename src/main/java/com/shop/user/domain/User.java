package com.shop.user.domain;

import com.shop.shared.domain.UserId;
import java.util.Objects;
import java.util.regex.Pattern;

public class User {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserId id;
    private final String email;
    private final String passwordHash;
    private final UserRole role;
    private boolean active;

    public User(UserId id, String email, String passwordHash, UserRole role) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.email = normalizeEmail(email);
        this.passwordHash = normalizePasswordHash(passwordHash);
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.active = true;
    }

    public UserId getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    private String normalizeEmail(String value) {
        Objects.requireNonNull(value, "email must not be null");
        String trimmed = value.trim();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("email must be valid");
        }
        return trimmed;
    }

    private String normalizePasswordHash(String value) {
        Objects.requireNonNull(value, "passwordHash must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("passwordHash must not be blank");
        }
        return trimmed;
    }
}
