package com.nonan.feature.debt.repository;

import com.nonan.feature.debt.entity.Debt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DebtRepository extends JpaRepository<Debt, UUID> {
    List<Debt> findByMomentId(UUID momentId);
    
    @Query("SELECT d FROM Debt d JOIN d.moment m WHERE m.group.id = :groupId")
    List<Debt> findByGroupId(@Param("groupId") UUID groupId);
    
    @Query("SELECT d FROM Debt d WHERE (d.fromUser.id = :userId OR d.toUser.id = :userId) AND d.settled = false")
    List<Debt> findActiveDebtsByUserId(@Param("userId") UUID userId);
    
    void deleteByMomentId(UUID momentId);
}
