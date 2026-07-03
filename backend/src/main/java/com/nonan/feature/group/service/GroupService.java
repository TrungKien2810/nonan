package com.nonan.feature.group.service;

import com.nonan.common.PageResponse;
import com.nonan.feature.group.dto.GroupRequest;
import com.nonan.feature.group.dto.GroupResponse;

import java.util.UUID;

public interface GroupService {
    GroupResponse createGroup(UUID userId, GroupRequest request);
    GroupResponse getGroupById(UUID userId, UUID groupId);
    PageResponse<GroupResponse> getUserGroups(UUID userId, int page, int size);
    GroupResponse updateGroup(UUID userId, UUID groupId, GroupRequest request);
    void deleteGroup(UUID userId, UUID groupId);
    
    String generateInviteCode(UUID userId, UUID groupId);
    GroupResponse joinGroup(UUID userId, String inviteCode);
    void removeMember(UUID requesterId, UUID groupId, UUID memberId);
}
