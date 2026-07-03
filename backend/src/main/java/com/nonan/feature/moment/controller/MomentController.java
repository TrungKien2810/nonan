package com.nonan.feature.moment.controller;

import com.nonan.common.ApiResponse;
import com.nonan.common.AppConstants;
import com.nonan.common.PageResponse;
import com.nonan.feature.moment.dto.MomentDetailResponse;
import com.nonan.feature.moment.dto.MomentRequest;
import com.nonan.feature.moment.dto.MomentResponse;
import com.nonan.feature.moment.service.MomentService;
import com.nonan.security.SecurityUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class MomentController {

    private final MomentService momentService;

    public MomentController(MomentService momentService) {
        this.momentService = momentService;
    }

    @PostMapping("/groups/{groupId}/moments")
    public ResponseEntity<ApiResponse<MomentDetailResponse>> createMoment(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId,
            @Valid @RequestBody MomentRequest request) {
        MomentDetailResponse response = momentService.createMoment(securityUser.getId(), groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Moment created successfully", response));
    }

    @GetMapping("/groups/{groupId}/moments")
    public ResponseEntity<ApiResponse<PageResponse<MomentResponse>>> getGroupMoments(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID groupId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<MomentResponse> response = momentService.getGroupMoments(securityUser.getId(), groupId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/moments/{momentId}")
    public ResponseEntity<ApiResponse<MomentDetailResponse>> getMoment(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID momentId) {
        MomentDetailResponse response = momentService.getMoment(securityUser.getId(), momentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/moments/{momentId}")
    public ResponseEntity<ApiResponse<MomentDetailResponse>> updateMoment(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID momentId,
            @Valid @RequestBody MomentRequest request) {
        MomentDetailResponse response = momentService.updateMoment(securityUser.getId(), momentId, request);
        return ResponseEntity.ok(ApiResponse.success("Moment updated successfully", response));
    }

    @DeleteMapping("/moments/{momentId}")
    public ResponseEntity<ApiResponse<Void>> deleteMoment(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID momentId) {
        momentService.deleteMoment(securityUser.getId(), momentId);
        return ResponseEntity.ok(ApiResponse.success("Moment deleted successfully"));
    }

    @PostMapping("/moments/{momentId}/participants/{participantId}")
    public ResponseEntity<ApiResponse<Void>> addParticipant(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID momentId,
            @PathVariable UUID participantId) {
        momentService.addParticipant(securityUser.getId(), momentId, participantId);
        return ResponseEntity.ok(ApiResponse.success("Participant added successfully"));
    }

    @DeleteMapping("/moments/{momentId}/participants/{participantId}")
    public ResponseEntity<ApiResponse<Void>> removeParticipant(
            @AuthenticationPrincipal SecurityUser securityUser,
            @PathVariable UUID momentId,
            @PathVariable UUID participantId) {
        momentService.removeParticipant(securityUser.getId(), momentId, participantId);
        return ResponseEntity.ok(ApiResponse.success("Participant removed successfully"));
    }
}
