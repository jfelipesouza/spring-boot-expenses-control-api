package com.jfelipeosouza.saldos.modules.expenses.services;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;
import com.jfelipeosouza.saldos.modules.expenses.in.CreateRecurrenceRequest;
import com.jfelipeosouza.saldos.modules.expenses.in.UpdateRecurrenceRequest;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;
import com.jfelipeosouza.saldos.modules.expenses.out.RecurrenceResponse;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpenseRecurrenceRepository;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpensesRepository;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.services.CurrentUserService;

@Service
public class ExpenseRecurrenceService {

    private final ExpenseRecurrenceRepository recurrenceRepository;
    private final ExpensesRepository expensesRepository;
    private final CurrentUserService currentUserService;

    public ExpenseRecurrenceService(
        ExpenseRecurrenceRepository recurrenceRepository,
        ExpensesRepository expensesRepository,
        CurrentUserService currentUserService
    ) {
        this.recurrenceRepository = recurrenceRepository;
        this.expensesRepository = expensesRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public RecurrenceResponse create(CreateRecurrenceRequest request) {
        UserModel user = currentUserService.requireCurrentUser();
        validateConfiguration(
            request.startDate(), request.recurrenceType(), request.intervalMonths(),
            request.endDate(), request.occurrenceLimit(), null
        );
        ExpenseRecurrenceModel recurrence = new ExpenseRecurrenceModel();
        recurrence.setUser(user);
        applyConfiguration(recurrence, request.name(), request.description(), request.value(),
            request.startDate(), request.recurrenceType(), request.intervalMonths(),
            request.endDate(), request.occurrenceLimit());
        return toResponse(recurrenceRepository.save(recurrence));
    }

    @Transactional(readOnly = true)
    public List<RecurrenceResponse> list() {
        UserModel user = currentUserService.requireCurrentUser();
        return recurrenceRepository.findAllByUser_Id(user.getId()).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public RecurrenceResponse get(UUID id) {
        UserModel user = currentUserService.requireCurrentUser();
        return toResponse(findOwned(id, user.getId()));
    }

    @Transactional
    public RecurrenceResponse update(UUID id, UpdateRecurrenceRequest request) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpenseRecurrenceModel recurrence = findOwned(id, user.getId());
        if (Boolean.TRUE.equals(recurrence.getFinished())) {
            throw new ConflictException("Finished recurrences cannot be changed");
        }
        LocalDate lastGenerated = recurrence.getLastGeneratedDueDate();
        validateConfiguration(
            request.startDate(), request.recurrenceType(), request.intervalMonths(),
            request.endDate(), request.occurrenceLimit(), lastGenerated
        );
        applyConfiguration(recurrence, request.name(), request.description(), request.value(),
            request.startDate(), request.recurrenceType(), request.intervalMonths(),
            request.endDate(), request.occurrenceLimit());

        long generatedCount = expensesRepository.countByRecurrence_Id(recurrence.getId());
        if (request.occurrenceLimit() != null && generatedCount >= request.occurrenceLimit()) {
            finish(recurrence);
        }
        return toResponse(recurrenceRepository.save(recurrence));
    }

    @Transactional
    public RecurrenceResponse pause(UUID id) {
        ExpenseRecurrenceModel recurrence = findCurrentOwned(id);
        ensureNotFinished(recurrence);
        recurrence.setActive(false);
        return toResponse(recurrenceRepository.save(recurrence));
    }

    @Transactional
    public RecurrenceResponse resume(UUID id) {
        ExpenseRecurrenceModel recurrence = findCurrentOwned(id);
        ensureNotFinished(recurrence);
        recurrence.setActive(true);
        return toResponse(recurrenceRepository.save(recurrence));
    }

    @Transactional
    public RecurrenceResponse finish(UUID id) {
        ExpenseRecurrenceModel recurrence = findCurrentOwned(id);
        finish(recurrence);
        return toResponse(recurrenceRepository.save(recurrence));
    }

    @Transactional
    public RecurrenceResponse delete(UUID id) {
        return finish(id);
    }

    private void finish(ExpenseRecurrenceModel recurrence) {
        recurrence.setActive(false);
        recurrence.setFinished(true);
    }

    private ExpenseRecurrenceModel findCurrentOwned(UUID id) {
        UserModel user = currentUserService.requireCurrentUser();
        return findOwned(id, user.getId());
    }

    private ExpenseRecurrenceModel findOwned(UUID id, UUID userId) {
        return recurrenceRepository.findByIdAndUser_Id(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Recurrence not found"));
    }

    private void ensureNotFinished(ExpenseRecurrenceModel recurrence) {
        if (Boolean.TRUE.equals(recurrence.getFinished())) {
            throw new ConflictException("Finished recurrences cannot be changed");
        }
    }

    private void validateConfiguration(
        LocalDate startDate,
        RecurrenceType type,
        Integer intervalMonths,
        LocalDate endDate,
        Integer occurrenceLimit,
        LocalDate lastGeneratedDate
    ) {
        if (intervalMonths == null || intervalMonths <= 0) {
            throw new IllegalArgumentException("intervalMonths must be greater than zero");
        }
        if (type == RecurrenceType.UNTIL_DATE) {
            if (endDate == null || occurrenceLimit != null || endDate.isBefore(startDate)) {
                throw new IllegalArgumentException(
                    "UNTIL_DATE requires endDate on or after startDate and no occurrenceLimit"
                );
            }
        } else if (type == RecurrenceType.OCCURRENCES) {
            if (occurrenceLimit == null || occurrenceLimit <= 0 || endDate != null) {
                throw new IllegalArgumentException(
                    "OCCURRENCES requires a positive occurrenceLimit and no endDate"
                );
            }
        } else if (type == RecurrenceType.INFINITE) {
            if (endDate != null || occurrenceLimit != null) {
                throw new IllegalArgumentException("INFINITE does not accept endDate or occurrenceLimit");
            }
        } else {
            throw new IllegalArgumentException("A valid recurrenceType is required");
        }
        if (lastGeneratedDate != null && endDate != null && endDate.isBefore(lastGeneratedDate)) {
            throw new IllegalArgumentException("endDate cannot precede an already generated occurrence");
        }
    }

    private void applyConfiguration(
        ExpenseRecurrenceModel recurrence,
        String name,
        String description,
        String value,
        LocalDate startDate,
        RecurrenceType type,
        Integer intervalMonths,
        LocalDate endDate,
        Integer occurrenceLimit
    ) {
        recurrence.setName(name);
        recurrence.setDescription(description);
        recurrence.setValue(ExpenseValueValidator.normalize(value));
        recurrence.setStartDate(startDate);
        recurrence.setRecurrenceType(type);
        recurrence.setIntervalMonths(intervalMonths);
        recurrence.setEndDate(endDate);
        recurrence.setOccurrenceLimit(occurrenceLimit);
        if (recurrence.getActive() == null) {
            recurrence.setActive(true);
        }
        if (recurrence.getFinished() == null) {
            recurrence.setFinished(false);
        }
    }

    private RecurrenceResponse toResponse(ExpenseRecurrenceModel recurrence) {
        return new RecurrenceResponse(
            recurrence.getId(),
            recurrence.getName(),
            recurrence.getDescription(),
            recurrence.getValue(),
            recurrence.getStartDate(),
            recurrence.getRecurrenceType(),
            recurrence.getIntervalMonths(),
            recurrence.getEndDate(),
            recurrence.getOccurrenceLimit(),
            Boolean.TRUE.equals(recurrence.getActive()),
            Boolean.TRUE.equals(recurrence.getFinished()),
            recurrence.getLastGeneratedDueDate(),
            recurrence.getCreatedAt(),
            recurrence.getUpdatedAt()
        );
    }
}
