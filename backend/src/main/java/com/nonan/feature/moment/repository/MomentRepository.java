package com.nonan.feature.moment.repository;

import com.nonan.feature.moment.entity.Moment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface MomentRepository extends JpaRepository<Moment, UUID> {
    Page<Moment> findByGroupId(UUID groupId, Pageable pageable);
    
    @Query("SELECT m FROM Moment m JOIN Participant p ON m.id = p.moment.id WHERE p.user.id = :userId")
    Page<Moment> findMomentsByParticipantUserId(@Param("userId") UUID userId, Pageable pageable);
    
    List<Moment> findByGroupIdAndMomentDateBetween(UUID groupId, LocalDate startDate, LocalDate endDate);
}
