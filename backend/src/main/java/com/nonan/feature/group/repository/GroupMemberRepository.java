package com.nonan.feature.group.repository;

import com.nonan.feature.group.entity.GroupMember;
import com.nonan.feature.group.entity.GroupRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {
    Page<GroupMember> findByGroupId(UUID groupId, Pageable pageable);
    Page<GroupMember> findByUserId(UUID userId, Pageable pageable);
    Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId);
    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);
    boolean existsByGroupIdAndUserIdAndRole(UUID groupId, UUID userId, GroupRole role);
    int countByGroupId(UUID groupId);
}
