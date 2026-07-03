package com.nonan.feature.group.service.impl;

import com.nonan.common.AccessDeniedException;
import com.nonan.common.BadRequestException;
import com.nonan.common.PageResponse;
import com.nonan.common.ResourceNotFoundException;
import com.nonan.feature.group.dto.GroupRequest;
import com.nonan.feature.group.dto.GroupResponse;
import com.nonan.feature.group.entity.Group;
import com.nonan.feature.group.entity.GroupMember;
import com.nonan.feature.group.entity.GroupRole;
import com.nonan.feature.group.mapper.GroupMapper;
import com.nonan.feature.group.repository.GroupMemberRepository;
import com.nonan.feature.group.repository.GroupRepository;
import com.nonan.feature.group.service.GroupService;
import com.nonan.feature.user.entity.User;
import com.nonan.feature.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final GroupMapper groupMapper;
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int INVITE_CODE_LENGTH = 8;
    private final SecureRandom random = new SecureRandom();

    public GroupServiceImpl(GroupRepository groupRepository,
                            GroupMemberRepository groupMemberRepository,
                            UserRepository userRepository,
                            GroupMapper groupMapper) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
        this.groupMapper = groupMapper;
    }

    @Override
    @Transactional
    public GroupResponse createGroup(UUID userId, GroupRequest request) {
        User user = getUser(userId);

        Group group = Group.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(user)
                .inviteCode(generateUniqueInviteCode())
                .build();

        group = groupRepository.save(group);

        GroupMember member = GroupMember.builder()
                .group(group)
                .user(user)
                .role(GroupRole.OWNER)
                .build();

        groupMemberRepository.save(member);

        GroupResponse response = groupMapper.toResponse(group);
        response.setCurrentUserRole(GroupRole.OWNER.name());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public GroupResponse getGroupById(UUID userId, UUID groupId) {
        Group group = getGroup(groupId);
        GroupMember membership = checkMembership(groupId, userId);
        
        GroupResponse response = groupMapper.toResponse(group);
        response.setCurrentUserRole(membership.getRole().name());
        response.setMemberCount(groupMemberRepository.countByGroupId(groupId));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GroupResponse> getUserGroups(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("joinedAt").descending());
        Page<GroupMember> memberPage = groupMemberRepository.findByUserId(userId, pageable);
        
        List<GroupResponse> content = memberPage.getContent().stream().map(member -> {
            GroupResponse response = groupMapper.toResponse(member.getGroup());
            response.setCurrentUserRole(member.getRole().name());
            response.setMemberCount(groupMemberRepository.countByGroupId(member.getGroup().getId()));
            return response;
        }).collect(Collectors.toList());

        return new PageResponse<>(content, page, size, memberPage.getTotalElements(), memberPage.getTotalPages(), memberPage.isLast());
    }

    @Override
    @Transactional
    public GroupResponse updateGroup(UUID userId, UUID groupId, GroupRequest request) {
        Group group = getGroup(groupId);
        GroupMember membership = checkMembership(groupId, userId);
        
        if (membership.getRole() == GroupRole.MEMBER) {
            throw new AccessDeniedException("Only admins and owners can update group details");
        }

        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group = groupRepository.save(group);

        GroupResponse response = groupMapper.toResponse(group);
        response.setCurrentUserRole(membership.getRole().name());
        return response;
    }

    @Override
    @Transactional
    public void deleteGroup(UUID userId, UUID groupId) {
        GroupMember membership = checkMembership(groupId, userId);
        
        if (membership.getRole() != GroupRole.OWNER) {
            throw new AccessDeniedException("Only the owner can delete this group");
        }
        
        groupRepository.deleteById(groupId);
    }

    @Override
    @Transactional
    public String generateInviteCode(UUID userId, UUID groupId) {
        Group group = getGroup(groupId);
        GroupMember membership = checkMembership(groupId, userId);
        
        if (membership.getRole() == GroupRole.MEMBER) {
            throw new AccessDeniedException("Only admins and owners can generate invite codes");
        }

        String newCode = generateUniqueInviteCode();
        group.setInviteCode(newCode);
        groupRepository.save(group);
        return newCode;
    }

    @Override
    @Transactional
    public GroupResponse joinGroup(UUID userId, String inviteCode) {
        Group group = groupRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new BadRequestException("Invalid or expired invite code"));
        
        User user = getUser(userId);

        if (groupMemberRepository.existsByGroupIdAndUserId(group.getId(), userId)) {
            throw new BadRequestException("You are already a member of this group");
        }

        GroupMember newMember = GroupMember.builder()
                .group(group)
                .user(user)
                .role(GroupRole.MEMBER)
                .build();

        groupMemberRepository.save(newMember);

        GroupResponse response = groupMapper.toResponse(group);
        response.setCurrentUserRole(GroupRole.MEMBER.name());
        return response;
    }

    @Override
    @Transactional
    public void removeMember(UUID requesterId, UUID groupId, UUID memberId) {
        GroupMember requester = checkMembership(groupId, requesterId);
        GroupMember target = checkMembership(groupId, memberId);

        if (requesterId.equals(memberId)) {
            if (requester.getRole() == GroupRole.OWNER) {
                throw new BadRequestException("Owner cannot leave the group without transferring ownership");
            }
        } else {
            if (requester.getRole() == GroupRole.MEMBER) {
                throw new AccessDeniedException("You do not have permission to remove members");
            }
            if (requester.getRole() == GroupRole.ADMIN && target.getRole() != GroupRole.MEMBER) {
                throw new AccessDeniedException("Admins can only remove regular members");
            }
        }

        groupMemberRepository.delete(target);
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Group getGroup(UUID groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", "id", groupId));
    }
    
    private GroupMember checkMembership(UUID groupId, UUID userId) {
        return groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new AccessDeniedException("You are not a member of this group"));
    }

    private String generateUniqueInviteCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(INVITE_CODE_LENGTH);
            for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            code = sb.toString();
        } while (groupRepository.existsByInviteCode(code));
        return code;
    }
}
