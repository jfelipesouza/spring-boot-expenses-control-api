package com.jfelipeosouza.saldos.modules.incomes.services;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.CreateIncomeRecordRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.CreateIncomeSourceRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.UpdateIncomeRecordRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.UpdateIncomeSourceRequest;
import com.jfelipeosouza.saldos.modules.incomes.models.IncomeRecordModel;
import com.jfelipeosouza.saldos.modules.incomes.models.IncomeSourceModel;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeRecordDTO;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeSourceDTO;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeRecordRepository;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeSourceRepository;
import com.jfelipeosouza.saldos.modules.users.services.CurrentUserService;

@Service
public class IncomeService {

    private final IncomeSourceRepository sourceRepository;
    private final IncomeRecordRepository recordRepository;
    private final CurrentUserService currentUserService;

    public IncomeService(
        IncomeSourceRepository sourceRepository,
        IncomeRecordRepository recordRepository,
        CurrentUserService currentUserService
    ) {
        this.sourceRepository = sourceRepository;
        this.recordRepository = recordRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public IncomeSourceDTO createSource(CreateIncomeSourceRequest request) {
        IncomeSourceModel source = new IncomeSourceModel();
        source.setUser(currentUserService.requireCurrentUser());
        source.setName(request.name().trim());
        source.setType(request.type());
        source.setVariable(request.variable());
        source.setActive(true);
        return toSourceDto(sourceRepository.save(source));
    }

    @Transactional(readOnly = true)
    public List<IncomeSourceDTO> listSources() {
        UUID userId = currentUserService.requireCurrentUser().getId();
        return sourceRepository.findAllByUser_IdOrderByNameAsc(userId).stream()
            .map(this::toSourceDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public IncomeSourceDTO getSource(UUID sourceId) {
        return toSourceDto(findOwnedSource(sourceId));
    }

    @Transactional
    public IncomeSourceDTO updateSource(UUID sourceId, UpdateIncomeSourceRequest request) {
        IncomeSourceModel source = findOwnedSource(sourceId);
        source.setName(request.name().trim());
        source.setType(request.type());
        source.setVariable(request.variable());
        return toSourceDto(sourceRepository.save(source));
    }

    @Transactional
    public IncomeSourceDTO setSourceActive(UUID sourceId, boolean active) {
        IncomeSourceModel source = findOwnedSource(sourceId);
        source.setActive(active);
        return toSourceDto(sourceRepository.save(source));
    }

    @Transactional
    public IncomeSourceDTO deleteSource(UUID sourceId) {
        IncomeSourceModel source = findOwnedSource(sourceId);
        source.setActive(false);
        if (recordRepository.existsByIncomeSource_Id(sourceId)) {
            return toSourceDto(sourceRepository.save(source));
        }
        sourceRepository.delete(source);
        return toSourceDto(source);
    }

    @Transactional
    public IncomeRecordDTO createRecord(CreateIncomeRecordRequest request) {
        IncomeSourceModel source = findOwnedSource(request.sourceId());
        if (!source.isActive()) {
            throw new ConflictException("Cannot add records to an inactive income source");
        }

        LocalDate referenceMonth = monthStart(request.referenceMonth());
        if (recordRepository.existsByIncomeSource_IdAndReferenceMonth(source.getId(), referenceMonth)) {
            throw new ConflictException("An income record already exists for this source and month");
        }

        IncomeRecordModel record = new IncomeRecordModel();
        record.setIncomeSource(source);
        record.setReferenceMonth(referenceMonth);
        record.setValue(IncomeValueValidator.normalize(request.value()));
        setReceiptState(record, request.received(), request.receivedAt());
        return toRecordDto(recordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<IncomeRecordDTO> searchRecords(
        UUID sourceId,
        LocalDate startMonth,
        LocalDate endMonth,
        Boolean received
    ) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        LocalDate normalizedStart = startMonth == null ? null : monthStart(startMonth);
        LocalDate normalizedEnd = endMonth == null ? null : monthStart(endMonth);
        validateMonthRange(normalizedStart, normalizedEnd);
        return recordRepository.searchForUser(userId, sourceId, normalizedStart, normalizedEnd, received).stream()
            .map(this::toRecordDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public IncomeRecordDTO getRecord(UUID recordId) {
        return toRecordDto(findOwnedRecord(recordId));
    }

    @Transactional
    public IncomeRecordDTO updateRecord(UUID recordId, UpdateIncomeRecordRequest request) {
        IncomeRecordModel record = findOwnedRecord(recordId);
        IncomeSourceModel source = findOwnedSource(request.sourceId());
        LocalDate referenceMonth = monthStart(request.referenceMonth());
        if (recordRepository.existsByIncomeSource_IdAndReferenceMonth(source.getId(), referenceMonth)
            && (!source.getId().equals(record.getIncomeSource().getId())
                || !referenceMonth.equals(record.getReferenceMonth()))) {
            throw new ConflictException("An income record already exists for this source and month");
        }

        record.setIncomeSource(source);
        record.setReferenceMonth(referenceMonth);
        record.setValue(IncomeValueValidator.normalize(request.value()));
        setReceiptState(record, request.received(), request.receivedAt());
        return toRecordDto(recordRepository.save(record));
    }

    @Transactional
    public IncomeRecordDTO markReceived(UUID recordId) {
        IncomeRecordModel record = findOwnedRecord(recordId);
        if (!record.isReceived()) {
            record.setReceived(true);
            record.setReceivedAt(LocalDate.now());
        }
        return toRecordDto(recordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(UUID recordId) {
        IncomeRecordModel record = findOwnedRecord(recordId);
        if (record.isReceived()) {
            throw new ConflictException("Received income records cannot be deleted");
        }
        recordRepository.delete(record);
    }

    @Transactional(readOnly = true)
    public List<IncomeRecordDTO> sourceHistory(UUID sourceId) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        findOwnedSource(sourceId);
        return recordRepository
            .findAllByIncomeSource_IdAndIncomeSource_User_IdOrderByReferenceMonthDesc(sourceId, userId).stream()
            .map(this::toRecordDto)
            .toList();
    }

    private void setReceiptState(IncomeRecordModel record, boolean received, LocalDate receivedAt) {
        if (!received && receivedAt != null) {
            throw new IllegalArgumentException("receivedAt can only be set for a received record");
        }
        record.setReceived(received);
        record.setReceivedAt(received ? (receivedAt == null ? LocalDate.now() : receivedAt) : null);
    }

    private LocalDate monthStart(LocalDate date) {
        return YearMonth.from(date).atDay(1);
    }

    private void validateMonthRange(LocalDate startMonth, LocalDate endMonth) {
        if (startMonth != null && endMonth != null && startMonth.isAfter(endMonth)) {
            throw new IllegalArgumentException("startMonth must not be after endMonth");
        }
    }

    private IncomeSourceModel findOwnedSource(UUID sourceId) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        return sourceRepository.findByIdAndUser_Id(sourceId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Income source not found"));
    }

    private IncomeRecordModel findOwnedRecord(UUID recordId) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        return recordRepository.findByIdAndIncomeSource_User_Id(recordId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Income record not found"));
    }

    private IncomeSourceDTO toSourceDto(IncomeSourceModel source) {
        return new IncomeSourceDTO(
            source.getId(),
            source.getName(),
            source.getType(),
            source.isVariable(),
            source.isActive()
        );
    }

    private IncomeRecordDTO toRecordDto(IncomeRecordModel record) {
        return new IncomeRecordDTO(
            record.getId(),
            record.getIncomeSource().getId(),
            record.getIncomeSource().getName(),
            record.getReferenceMonth(),
            record.getValue(),
            record.isReceived(),
            record.getReceivedAt()
        );
    }
}
