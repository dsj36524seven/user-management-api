package com.portfolio.usermanagement.websocket;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationEvent {

    public enum EventType {
        USER_CREATED,
        USER_UPDATED,
        USER_DELETED
    }

    private EventType type;
    private String message;
    private String userId;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // Static factory methods for clean event creation
    public static NotificationEvent userCreated(String userId, String fullName) {
        return NotificationEvent.builder()
                .type(EventType.USER_CREATED)
                .message("New user registered: " + fullName)
                .userId(userId)
                .build();
    }

    public static NotificationEvent userUpdated(String userId, String fullName) {
        return NotificationEvent.builder()
                .type(EventType.USER_UPDATED)
                .message("User updated: " + fullName)
                .userId(userId)
                .build();
    }

    public static NotificationEvent userDeleted(String userId) {
        return NotificationEvent.builder()
                .type(EventType.USER_DELETED)
                .message("User deleted: " + userId)
                .userId(userId)
                .build();
    }
}
