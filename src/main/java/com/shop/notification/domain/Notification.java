package com.shop.notification.domain;

import com.shop.shared.domain.UserId;
import java.time.Instant;
import java.util.Objects;

public class Notification {
    private final UserId userId;
    private final NotificationChannel channel;
    private final String subject;
    private final String body;
    private NotificationStatus status;
    private final Instant createdAt;

    public Notification(UserId userId, NotificationChannel channel, String subject, String body) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.channel = Objects.requireNonNull(channel, "channel must not be null");
        this.subject = normalizeText(subject, "subject");
        this.body = normalizeText(body, "body");
        this.status = NotificationStatus.QUEUED;
        this.createdAt = Instant.now();
    }

    public UserId getUserId() {
        return userId;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void markSent() {
        if (status == NotificationStatus.FAILED) {
            throw new IllegalStateException("Failed notification cannot be marked sent");
        }
        status = NotificationStatus.SENT;
    }

    public void markFailed() {
        status = NotificationStatus.FAILED;
    }

    private String normalizeText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }
}
