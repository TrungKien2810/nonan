package com.nonan.feature.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class UserResponse {
    private UUID id;
    private String fullName;
    private String username;
    private String email;
    private String avatarUrl;
    private Instant createdAt;
}
