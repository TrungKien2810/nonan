package com.nonan.feature.moment.service;

import com.nonan.common.PageResponse;
import com.nonan.feature.moment.dto.MomentDetailResponse;
import com.nonan.feature.moment.dto.MomentRequest;
import com.nonan.feature.moment.dto.MomentResponse;

import java.util.List;
import java.util.UUID;

public interface MomentService {
    MomentDetailResponse createMoment(UUID userId, UUID groupId, MomentRequest request);
    MomentDetailResponse getMoment(UUID userId, UUID momentId);
    PageResponse<MomentResponse> getGroupMoments(UUID userId, UUID groupId, int page, int size);
    MomentDetailResponse updateMoment(UUID userId, UUID momentId, MomentRequest request);
    void deleteMoment(UUID userId, UUID momentId);
    
    void addParticipant(UUID userId, UUID momentId, UUID participantUserId);
    void removeParticipant(UUID userId, UUID momentId, UUID participantUserId);
    
    // Additional methods for timeline and calendar will be added here
}
