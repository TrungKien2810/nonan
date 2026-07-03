package com.nonan.feature.group.controller;

import com.nonan.common.ApiResponse;
import com.nonan.common.AppConstants;
import com.nonan.common.PageResponse;
import com.nonan.feature.group.dto.GroupRequest;
import com.nonan.feature.group.dto.GroupResponse;
import com.nonan.feature.group.service.GroupService;
import com.nonan.security.SecurityUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GroupResponse>> createGroup(
            @AuthenticationPrincipal SecurityUser securityUser,
            @Valid @RequestBody GroupRequest request) {
        GroupResponse response = groupService.createGroup(securityUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Group created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<GroupResponse>>> getUserGroups(
            @AuthenticationPrincipal SecurityUser securityUser,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<GroupResponse> response = groupService.getUserGroups(securityUser.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<ApiResponse<GroupResponse>> getGroup(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId) {
        GroupResponse response = groupService.getGroupById(securityUser.getId(), groupId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<ApiResponse<GroupResponse>> updateGroup(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId,
            @Valid @RequestBody GroupRequest request) {
        GroupResponse response = groupService.updateGroup(securityUser.getId(), groupId, request);
        return ResponseEntity.ok(ApiResponse.success("Group updated successfully", response));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<ApiResponse<Void>> deleteGroup(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId) {
        groupService.deleteGroup(securityUser.getId(), groupId);
        return ResponseEntity.ok(ApiResponse.success("Group deleted successfully"));
    }

    @PostMapping("/{groupId}/invite-code")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateInviteCode(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId) {
        String newCode = groupService.generateInviteCode(securityUser.getId(), groupId);
        return ResponseEntity.ok(ApiResponse.success(Map.of("inviteCode", newCode)));
    }

    @PostMapping("/join")
    public ResponseEntity<ApiResponse<GroupResponse>> joinGroup(
            @AuthenticationPrincipal SecurityUser securityUser,
            @RequestParam String inviteCode) {
        GroupResponse response = groupService.joinGroup(securityUser.getId(), inviteCode);
        return ResponseEntity.ok(ApiResponse.success("Joined group successfully", response));
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId,
            @PathVariable UUID memberId) {
        groupService.removeMember(securityUser.getId(), groupId, memberId);
        return ResponseEntity.ok(ApiResponse.success("Member removed successfully"));
    }
}
