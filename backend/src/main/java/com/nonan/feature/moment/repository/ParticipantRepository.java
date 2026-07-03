package com.nonan.feature.moment.repository;

import com.nonan.feature.moment.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, UUID> {
    List<Participant> findByMomentId(UUID momentId);
    Optional<Participant> findByMomentIdAndUserId(UUID momentId, UUID userId);
    boolean existsByMomentIdAndUserId(UUID momentId, UUID userId);
    void deleteByMomentId(UUID momentId);
}
