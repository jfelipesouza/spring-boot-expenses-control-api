package com.jfelipeosouza.saldos.modules.expenses.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;

public interface ExpenseRecurrenceRepository extends JpaRepository<ExpenseRecurrenceModel, UUID> {

    Optional<ExpenseRecurrenceModel> findByIdAndUser_Id(UUID id, UUID userId);

    List<ExpenseRecurrenceModel> findAllByUser_Id(UUID userId);

    List<ExpenseRecurrenceModel> findAllByUser_IdAndActiveTrueAndFinishedFalse(UUID userId);

    @Query("select recurrence.id from ExpenseRecurrenceModel recurrence "
        + "where recurrence.active = true and recurrence.finished = false")
    List<UUID> findIdsEligibleForGeneration();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select recurrence from ExpenseRecurrenceModel recurrence where recurrence.id = :id")
    Optional<ExpenseRecurrenceModel> findByIdForUpdate(@Param("id") UUID id);
}
