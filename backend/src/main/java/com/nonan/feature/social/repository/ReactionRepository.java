package com.nonan.feature.social.repository;

import com.nonan.feature.social.entity.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, UUID> {
    List<Reaction> findByMomentId(UUID momentId);
    Optional<Reaction> findByMomentIdAndUserId(UUID momentId, UUID userId);
}
