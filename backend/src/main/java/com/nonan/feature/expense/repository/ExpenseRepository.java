package com.nonan.feature.expense.repository;

import com.nonan.feature.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    List<Expense> findByMomentId(UUID momentId);
    Optional<Expense> findByMomentIdAndId(UUID momentId, UUID expenseId);
    void deleteByMomentId(UUID momentId);
}
