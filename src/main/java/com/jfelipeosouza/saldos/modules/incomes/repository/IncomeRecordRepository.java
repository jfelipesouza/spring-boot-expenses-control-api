package com.jfelipeosouza.saldos.modules.incomes.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jfelipeosouza.saldos.modules.incomes.models.IncomeRecordModel;

public interface IncomeRecordRepository extends JpaRepository<IncomeRecordModel, UUID> {

    Optional<IncomeRecordModel> findByIdAndIncomeSource_User_Id(UUID id, UUID userId);

    List<IncomeRecordModel> findAllByIncomeSource_IdAndIncomeSource_User_IdOrderByReferenceMonthDesc(
        UUID sourceId,
        UUID userId
    );

    boolean existsByIncomeSource_Id(UUID sourceId);

    boolean existsByIncomeSource_IdAndReferenceMonth(UUID sourceId, LocalDate referenceMonth);

    Optional<IncomeRecordModel> findTopByIncomeSource_IdAndReferenceMonthLessThanOrderByReferenceMonthDesc(
        UUID sourceId,
        LocalDate referenceMonth
    );

    @Query("select record from IncomeRecordModel record "
        + "where record.incomeSource.user.id = :userId "
        + "and (:sourceId is null or record.incomeSource.id = :sourceId) "
        + "and (:startMonth is null or record.referenceMonth >= :startMonth) "
        + "and (:endMonth is null or record.referenceMonth <= :endMonth) "
        + "and (:received is null or record.received = :received) "
        + "order by record.referenceMonth desc, record.createdAt desc")
    List<IncomeRecordModel> searchForUser(
        @Param("userId") UUID userId,
        @Param("sourceId") UUID sourceId,
        @Param("startMonth") LocalDate startMonth,
        @Param("endMonth") LocalDate endMonth,
        @Param("received") Boolean received
    );
}
