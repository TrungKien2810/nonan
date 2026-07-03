package com.nonan.feature.moment.dto;

import com.nonan.feature.user.dto.UserResponse;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class MomentDetailResponse {
    private UUID id;
    private String title;
    private String description;
    private String imageUrl;
    private String location;
    private LocalDate momentDate;
    private UUID groupId;
    private UserResponse createdBy;
    private List<UserResponse> participants;
}
