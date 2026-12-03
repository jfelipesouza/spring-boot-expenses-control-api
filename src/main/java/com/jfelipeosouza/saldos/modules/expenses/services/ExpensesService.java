package com.jfelipeosouza.saldos.modules.expenses.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseType;
import com.jfelipeosouza.saldos.modules.expenses.in.CreateExpenseRequest;
import com.jfelipeosouza.saldos.modules.expenses.in.UpdateExpenseRequest;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseResponse;
import com.jfelipeosouza.saldos.modules.expenses.out.PagedResponse;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpensesRepository;
import com.jfelipeosouza.saldos.modules.expenses.specifications.ExpenseSpecification;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.services.CurrentUserService;

@Service
public class ExpensesService {

    private static final int MAX_PAGE_SIZE = 100;
    private final ExpensesRepository expensesRepository;
    private final CurrentUserService currentUserService;

    public ExpensesService(ExpensesRepository expensesRepository, CurrentUserService currentUserService) {
        this.expensesRepository = expensesRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpensesModel expense = new ExpensesModel();
        expense.setName(request.name());
        expense.setDescription(request.description());
        expense.setValue(ExpenseValueValidator.normalize(request.value()));
        expense.setDueDate(request.dueDate());
        expense.setStatus(ExpenseStatus.PENDING);
        expense.setUser(user);
        return toResponse(expensesRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(UUID id) {
        UserModel user = currentUserService.requireCurrentUser();
        return toResponse(findOwnedExpense(id, user.getId()));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ExpenseResponse> searchExpenses(
        ExpenseStatus status,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal minValue,
        BigDecimal maxValue,
        String name,
        String description,
        UUID recurrenceId,
        ExpenseType type,
        Boolean paid,
        int page,
        int size,
        String sortBy,
        String direction
    ) {
        UserModel user = currentUserService.requireCurrentUser();
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("page must be non-negative and size must be between 1 and 100");
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
        validateFilterMoney(minValue, "minValue");
        validateFilterMoney(maxValue, "maxValue");
        if (minValue != null && maxValue != null && minValue.compareTo(maxValue) > 0) {
            throw new IllegalArgumentException("minValue must be less than or equal to maxValue");
        }

        String sortProperty = switch (sortBy == null ? "dueDate" : sortBy) {
            case "name" -> "name";
            case "value" -> "numericValue";
            case "dueDate" -> "dueDate";
            case "createdAt" -> "createdAt";
            case "status" -> "status";
            default -> throw new IllegalArgumentException("sortBy is not an allowed field");
        };
        Sort.Direction sortDirection = switch (direction == null ? "ASC" : direction.toUpperCase(Locale.ROOT)) {
            case "ASC" -> Sort.Direction.ASC;
            case "DESC" -> Sort.Direction.DESC;
            default -> throw new IllegalArgumentException("direction must be ASC or DESC");
        };
        ExpenseType expenseType = type == null ? ExpenseType.ALL : type;

        Specification<ExpensesModel> specification = ExpenseSpecification.forUser(
            user.getId(), status, startDate, endDate, minValue, maxValue,
            name, description, recurrenceId, expenseType, paid
        );
        Page<ExpensesModel> results = expensesRepository.findAll(
            specification,
            PageRequest.of(page, size, Sort.by(sortDirection, sortProperty))
        );
        return new PagedResponse<>(
            results.map(this::toResponse).getContent(),
            results.getNumber(),
            results.getSize(),
            results.getTotalElements(),
            results.getTotalPages()
        );
    }

    @Transactional
    public ExpenseResponse updateExpense(UUID id, UpdateExpenseRequest request) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpensesModel expense = findOwnedExpense(id, user.getId());
        if (expense.getStatus() == ExpenseStatus.PAID || expense.getStatus() == ExpenseStatus.CANCELLED) {
            throw new ConflictException("Paid or cancelled expenses cannot be edited");
        }
        expense.setName(request.name());
        expense.setDescription(request.description());
        expense.setValue(ExpenseValueValidator.normalize(request.value()));
        expense.setDueDate(request.dueDate());
        return toResponse(expensesRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse payExpense(UUID id, LocalDate payDate) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpensesModel expense = findOwnedExpense(id, user.getId());
        if (expense.getStatus() == ExpenseStatus.CANCELLED) {
            throw new ConflictException("Reactivate a cancelled expense before paying it");
        }
        if (expense.getStatus() == ExpenseStatus.PAID) {
            throw new ConflictException("Expense is already paid");
        }
        expense.setPayDate(payDate);
        expense.setStatus(ExpenseStatus.PAID);
        return toResponse(expensesRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse cancelExpense(UUID id) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpensesModel expense = findOwnedExpense(id, user.getId());
        if (expense.getStatus() == ExpenseStatus.PAID) {
            throw new ConflictException("Paid expenses cannot be cancelled");
        }
        expense.setStatus(ExpenseStatus.CANCELLED);
        return toResponse(expensesRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse reactivateExpense(UUID id) {
        UserModel user = currentUserService.requireCurrentUser();
        ExpensesModel expense = findOwnedExpense(id, user.getId());
        if (expense.getStatus() != ExpenseStatus.CANCELLED) {
            throw new ConflictException("Only cancelled expenses can be reactivated");
        }
        expense.setStatus(ExpenseStatus.PENDING);
        expense.setPayDate(null);
        return toResponse(expensesRepository.save(expense));
    }

    private ExpensesModel findOwnedExpense(UUID id, UUID userId) {
        return expensesRepository.findByExpensesIdAndUser_Id(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
    }

    private ExpenseResponse toResponse(ExpensesModel expense) {
        ExpenseStatus status = expense.getStatus();
        if (status == ExpenseStatus.PENDING && expense.getDueDate().isBefore(LocalDate.now())) {
            status = ExpenseStatus.OVERDUE;
        }
        UUID recurrenceId = expense.getRecurrence() == null ? null : expense.getRecurrence().getId();
        return new ExpenseResponse(
            expense.getExpensesId(),
            expense.getName(),
            expense.getDescription(),
            expense.getValue(),
            expense.getDueDate(),
            expense.getPayDate(),
            status,
            recurrenceId,
            expense.getRecurrenceOccurrence(),
            expense.getCreatedAt(),
            expense.getUpdatedAt()
        );
    }

    private void validateFilterMoney(BigDecimal value, String fieldName) {
        if (value != null && (value.signum() < 0 || value.scale() > 2)) {
            throw new IllegalArgumentException(fieldName + " must be non-negative and have at most two decimal places");
        }
    }
}
