package com.nonan.feature.moment.service.impl;

import com.nonan.common.AccessDeniedException;
import com.nonan.common.BadRequestException;
import com.nonan.common.PageResponse;
import com.nonan.common.ResourceNotFoundException;
import com.nonan.feature.group.entity.Group;
import com.nonan.feature.group.repository.GroupMemberRepository;
import com.nonan.feature.group.repository.GroupRepository;
import com.nonan.feature.moment.dto.MomentDetailResponse;
import com.nonan.feature.moment.dto.MomentRequest;
import com.nonan.feature.moment.dto.MomentResponse;
import com.nonan.feature.moment.entity.Moment;
import com.nonan.feature.moment.entity.Participant;
import com.nonan.feature.moment.mapper.MomentMapper;
import com.nonan.feature.moment.repository.MomentRepository;
import com.nonan.feature.moment.repository.ParticipantRepository;
import com.nonan.feature.moment.service.MomentService;
import com.nonan.feature.user.dto.UserResponse;
import com.nonan.feature.user.entity.User;
import com.nonan.feature.user.mapper.UserMapper;
import com.nonan.feature.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MomentServiceImpl implements MomentService {

    private final MomentRepository momentRepository;
    private final ParticipantRepository participantRepository;
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final MomentMapper momentMapper;
    private final UserMapper userMapper;

    public MomentServiceImpl(MomentRepository momentRepository,
                             ParticipantRepository participantRepository,
                             GroupRepository groupRepository,
                             GroupMemberRepository groupMemberRepository,
                             UserRepository userRepository,
                             MomentMapper momentMapper,
                             UserMapper userMapper) {
        this.momentRepository = momentRepository;
        this.participantRepository = participantRepository;
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
        this.momentMapper = momentMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public MomentDetailResponse createMoment(UUID userId, UUID groupId, MomentRequest request) {
        checkGroupMembership(groupId, userId);
        
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", "id", groupId));
        User user = getUser(userId);

        Moment moment = Moment.builder()
                .group(group)
                .createdBy(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .momentDate(request.getMomentDate())
                .imageUrl(request.getImageUrl())
                .build();

        moment = momentRepository.save(moment);

        // Add creator as default participant
        Participant participant = Participant.builder()
                .moment(moment)
                .user(user)
                .build();
        participantRepository.save(participant);

        return buildDetailResponse(moment);
    }

    @Override
    @Transactional(readOnly = true)
    public MomentDetailResponse getMoment(UUID userId, UUID momentId) {
        Moment moment = getMomentEntity(momentId);
        checkGroupMembership(moment.getGroup().getId(), userId);
        return buildDetailResponse(moment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MomentResponse> getGroupMoments(UUID userId, UUID groupId, int page, int size) {
        checkGroupMembership(groupId, userId);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("momentDate").descending());
        Page<Moment> momentPage = momentRepository.findByGroupId(groupId, pageable);
        
        List<MomentResponse> content = momentPage.getContent().stream()
                .map(momentMapper::toResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(content, page, size, momentPage.getTotalElements(), momentPage.getTotalPages(), momentPage.isLast());
    }

    @Override
    @Transactional
    public MomentDetailResponse updateMoment(UUID userId, UUID momentId, MomentRequest request) {
        Moment moment = getMomentEntity(momentId);
        checkGroupMembership(moment.getGroup().getId(), userId);

        moment.setTitle(request.getTitle());
        moment.setDescription(request.getDescription());
        moment.setLocation(request.getLocation());
        moment.setMomentDate(request.getMomentDate());
        if (request.getImageUrl() != null) {
            moment.setImageUrl(request.getImageUrl());
        }

        moment = momentRepository.save(moment);
        return buildDetailResponse(moment);
    }

    @Override
    @Transactional
    public void deleteMoment(UUID userId, UUID momentId) {
        Moment moment = getMomentEntity(momentId);
        checkGroupMembership(moment.getGroup().getId(), userId);
        
        if (!moment.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can delete this moment");
        }
        
        momentRepository.deleteById(momentId);
    }

    @Override
    @Transactional
    public void addParticipant(UUID userId, UUID momentId, UUID participantUserId) {
        Moment moment = getMomentEntity(momentId);
        checkGroupMembership(moment.getGroup().getId(), userId);
        
        // Ensure the participant to be added is actually a member of the group
        checkGroupMembership(moment.getGroup().getId(), participantUserId);

        if (participantRepository.existsByMomentIdAndUserId(momentId, participantUserId)) {
            throw new BadRequestException("User is already a participant in this moment");
        }

        User participantUser = getUser(participantUserId);
        
        Participant participant = Participant.builder()
                .moment(moment)
                .user(participantUser)
                .build();
        
        participantRepository.save(participant);
    }

    @Override
    @Transactional
    public void removeParticipant(UUID userId, UUID momentId, UUID participantUserId) {
        Moment moment = getMomentEntity(momentId);
        checkGroupMembership(moment.getGroup().getId(), userId);
        
        Participant participant = participantRepository.findByMomentIdAndUserId(momentId, participantUserId)
                .orElseThrow(() -> new BadRequestException("User is not a participant in this moment"));

        participantRepository.delete(participant);
    }

    private Moment getMomentEntity(UUID momentId) {
        return momentRepository.findById(momentId)
                .orElseThrow(() -> new ResourceNotFoundException("Moment", "id", momentId));
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private void checkGroupMembership(UUID groupId, UUID userId) {
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new AccessDeniedException("You are not a member of this group");
        }
    }
    
    private MomentDetailResponse buildDetailResponse(Moment moment) {
        MomentDetailResponse response = momentMapper.toDetailResponse(moment);
        
        List<Participant> participants = participantRepository.findByMomentId(moment.getId());
        List<UserResponse> participantUsers = participants.stream()
                .map(p -> userMapper.toResponse(p.getUser()))
                .collect(Collectors.toList());
                
        response.setParticipants(participantUsers);
        return response;
    }
}
