package com.jfelipeosouza.saldos.modules.incomes.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jfelipeosouza.saldos.modules.incomes.models.IncomeSourceModel;

import jakarta.persistence.LockModeType;

public interface IncomeSourceRepository extends JpaRepository<IncomeSourceModel, UUID> {

    Optional<IncomeSourceModel> findByIdAndUser_Id(UUID id, UUID userId);

    List<IncomeSourceModel> findAllByUser_IdOrderByNameAsc(UUID userId);

    List<IncomeSourceModel> findAllByUser_Id(UUID userId);

    @Query("select source.id from IncomeSourceModel source "
        + "where source.active = true and source.variable = false and source.user is not null")
    List<UUID> findIdsEligibleForGeneration();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select source from IncomeSourceModel source where source.id = :id")
    Optional<IncomeSourceModel> findByIdForUpdate(@Param("id") UUID id);
}
