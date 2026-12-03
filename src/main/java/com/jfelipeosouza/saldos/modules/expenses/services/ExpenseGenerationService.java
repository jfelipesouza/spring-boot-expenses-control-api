package com.jfelipeosouza.saldos.modules.expenses.services;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpenseRecurrenceRepository;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpensesRepository;

@Service
public class ExpenseGenerationService {

    private final ExpenseRecurrenceRepository recurrenceRepository;
    private final ExpensesRepository expensesRepository;

    public ExpenseGenerationService(
        ExpenseRecurrenceRepository recurrenceRepository,
        ExpensesRepository expensesRepository
    ) {
        this.recurrenceRepository = recurrenceRepository;
        this.expensesRepository = expensesRepository;
    }

    @Scheduled(fixedDelayString = "${expenses.generation.fixed-delay:PT1H}")
    @Transactional
    public void generateDueExpenses() {
        generateDueExpenses(LocalDate.now());
    }

    @Transactional
    public int generateDueExpenses(LocalDate today) {
        List<UUID> recurrenceIds = recurrenceRepository.findIdsEligibleForGeneration();
        int generated = 0;
        for (UUID recurrenceId : recurrenceIds) {
            ExpenseRecurrenceModel recurrence = recurrenceRepository.findByIdForUpdate(recurrenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurrence disappeared during generation"));
            if (generateOneIfDue(recurrence, today)) {
                generated++;
            }
        }
        return generated;
    }

    private boolean generateOneIfDue(ExpenseRecurrenceModel recurrence, LocalDate today) {
        if (!Boolean.TRUE.equals(recurrence.getActive()) || Boolean.TRUE.equals(recurrence.getFinished())) {
            return false;
        }

        long generatedCount = expensesRepository.countByRecurrence_Id(recurrence.getId());
        if (hasReachedOccurrenceLimit(recurrence, generatedCount)) {
            finish(recurrence);
            return false;
        }

        LocalDate dueDate = RecurrenceSchedule.nextDueDate(recurrence);
        if (dueDate.isAfter(today)) {
            return false;
        }
        if (recurrence.getRecurrenceType() == RecurrenceType.UNTIL_DATE
            && dueDate.isAfter(recurrence.getEndDate())) {
            finish(recurrence);
            return false;
        }

        ExpensesModel expense = new ExpensesModel();
        expense.setName(recurrence.getName());
        expense.setDescription(recurrence.getDescription() == null ? recurrence.getName() : recurrence.getDescription());
        expense.setValue(ExpenseValueValidator.normalize(recurrence.getValue()));
        expense.setDueDate(dueDate);
        expense.setStatus(ExpenseStatus.PENDING);
        expense.setUser(recurrence.getUser());
        expense.setRecurrence(recurrence);
        expense.setRecurrenceOccurrence(Math.toIntExact(generatedCount + 1));
        if (expensesRepository.existsByRecurrence_IdAndRecurrenceOccurrence(
            recurrence.getId(), expense.getRecurrenceOccurrence())) {
            throw new ConflictException("The next recurrence occurrence already exists");
        }
        expensesRepository.save(expense);

        recurrence.setLastGeneratedDueDate(dueDate);
        if (hasReachedOccurrenceLimit(recurrence, generatedCount + 1)
            || (recurrence.getRecurrenceType() == RecurrenceType.UNTIL_DATE
                && RecurrenceSchedule.nextDueDate(recurrence).isAfter(recurrence.getEndDate()))) {
            finish(recurrence);
        }
        recurrenceRepository.save(recurrence);
        return true;
    }

    private boolean hasReachedOccurrenceLimit(ExpenseRecurrenceModel recurrence, long generatedCount) {
        return recurrence.getRecurrenceType() == RecurrenceType.OCCURRENCES
            && recurrence.getOccurrenceLimit() != null
            && generatedCount >= recurrence.getOccurrenceLimit();
    }

    private void finish(ExpenseRecurrenceModel recurrence) {
        recurrence.setActive(false);
        recurrence.setFinished(true);
        recurrenceRepository.save(recurrence);
    }
}
