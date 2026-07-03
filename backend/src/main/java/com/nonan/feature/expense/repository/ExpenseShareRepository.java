package com.nonan.feature.expense.repository;

import com.nonan.feature.expense.entity.ExpenseShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExpenseShareRepository extends JpaRepository<ExpenseShare, UUID> {
    List<ExpenseShare> findByExpenseId(UUID expenseId);
    List<ExpenseShare> findByUserId(UUID userId);
}
