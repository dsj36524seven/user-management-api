package com.portfolio.usermanagement.dto.response;

import com.portfolio.usermanagement.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class UserResponse {

    private UUID userId;
    private String userFirstname;
    private String userSurname;
    private String userEmail;
    private String userPhone;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .userFirstname(user.getUserFirstname())
                .userSurname(user.getUserSurname())
                .userEmail(user.getUserEmail())
                .userPhone(user.getUserPhone())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
