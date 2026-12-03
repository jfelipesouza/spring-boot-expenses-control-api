package com.jfelipeosouza.saldos.modules.expenses.repository;

import java.util.UUID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;

public interface ExpensesRepository extends JpaRepository<ExpensesModel, UUID>,
    JpaSpecificationExecutor<ExpensesModel> {

    Optional<ExpensesModel> findByExpensesIdAndUser_Id(UUID expensesId, UUID userId);

    List<ExpensesModel> findAllByUser_Id(UUID userId);

    List<ExpensesModel> findAllByUser_IdAndDueDateBetween(UUID userId, LocalDate startDate, LocalDate endDate);

    long countByRecurrence_Id(UUID recurrenceId);

    boolean existsByRecurrence_IdAndRecurrenceOccurrence(UUID recurrenceId, Integer occurrence);
}
