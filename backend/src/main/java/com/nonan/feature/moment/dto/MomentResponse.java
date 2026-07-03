package com.nonan.feature.moment.dto;

import com.nonan.feature.user.dto.UserResponse;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class MomentResponse {
    private UUID id;
    private String title;
    private String description;
    private String imageUrl;
    private String location;
    private LocalDate momentDate;
    private UUID groupId;
    private UserResponse createdBy;
    private int participantCount;
}
