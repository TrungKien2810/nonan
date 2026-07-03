package com.nonan.feature.group.dto;

import com.nonan.feature.user.dto.UserResponse;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class GroupResponse {
    private UUID id;
    private String name;
    private String description;
    private String avatarUrl;
    private String inviteCode;
    private UserResponse createdBy;
    private Instant createdAt;
    private int memberCount;
    private String currentUserRole;
}
