package com.jfelipeosouza.saldos.modules.incomes.services;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.modules.incomes.models.IncomeRecordModel;
import com.jfelipeosouza.saldos.modules.incomes.models.IncomeSourceModel;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeRecordRepository;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeSourceRepository;

@Service
public class IncomeGenerationService {

    private final IncomeSourceRepository sourceRepository;
    private final IncomeRecordRepository recordRepository;
    private final int horizonMonths;

    public IncomeGenerationService(
        IncomeSourceRepository sourceRepository,
        IncomeRecordRepository recordRepository,
        @Value("${incomes.generation.horizon-months:3}") int horizonMonths
    ) {
        if (horizonMonths < 1 || horizonMonths > 12) {
            throw new IllegalArgumentException("incomes.generation.horizon-months must be between 1 and 12");
        }
        this.sourceRepository = sourceRepository;
        this.recordRepository = recordRepository;
        this.horizonMonths = horizonMonths;
    }

    @Scheduled(fixedDelayString = "${incomes.generation.fixed-delay:PT1H}")
    @Transactional
    public void generateUpcomingRecords() {
        generateForMonth(YearMonth.now());
    }

    @Transactional
    public int generateForMonth(YearMonth currentMonth) {
        List<UUID> eligibleSourceIds = sourceRepository.findIdsEligibleForGeneration();
        int generated = 0;
        for (UUID sourceId : eligibleSourceIds) {
            Optional<IncomeSourceModel> lockedSource = sourceRepository.findByIdForUpdate(sourceId);
            if (lockedSource.isEmpty()) {
                continue;
            }
            IncomeSourceModel source = lockedSource.get();
            if (!source.isActive() || source.isVariable() || source.getUser() == null) {
                continue;
            }
            for (int offset = 1; offset <= horizonMonths; offset++) {
                YearMonth targetMonth = currentMonth.plusMonths(offset);
                if (recordRepository.existsByIncomeSource_IdAndReferenceMonth(
                    sourceId, targetMonth.atDay(1))) {
                    continue;
                }
                Optional<IncomeRecordModel> previous = recordRepository
                    .findTopByIncomeSource_IdAndReferenceMonthLessThanOrderByReferenceMonthDesc(
                        sourceId,
                        targetMonth.atDay(1)
                    );
                if (previous.isEmpty()) {
                    continue;
                }

                IncomeRecordModel generatedRecord = new IncomeRecordModel();
                generatedRecord.setIncomeSource(source);
                generatedRecord.setReferenceMonth(targetMonth.atDay(1));
                generatedRecord.setValue(previous.get().getValue());
                generatedRecord.setReceived(false);
                generatedRecord.setReceivedAt(null);
                recordRepository.save(generatedRecord);
                generated++;
            }
        }
        return generated;
    }
}
