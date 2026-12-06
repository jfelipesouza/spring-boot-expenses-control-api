package com.jfelipeosouza.saldos.modules.users.services;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.BadRequestException;
import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpenseRecurrenceRepository;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpensesRepository;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.out.UsersDTO;
import com.jfelipeosouza.saldos.modules.incomes.models.IncomeSourceModel;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeSourceRepository;
import com.jfelipeosouza.saldos.modules.users.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final ExpensesRepository expensesRepository;
    private final ExpenseRecurrenceRepository recurrenceRepository;
    private final IncomeSourceRepository incomeSourceRepository;

    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        CurrentUserService currentUserService,
        ExpensesRepository expensesRepository,
        ExpenseRecurrenceRepository recurrenceRepository,
        IncomeSourceRepository incomeSourceRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
        this.expensesRepository = expensesRepository;
        this.recurrenceRepository = recurrenceRepository;
        this.incomeSourceRepository = incomeSourceRepository;
    }

    @Transactional
    public void createUser(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is not valid for this operation");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("password must be at most 72 UTF-8 bytes");
        }
        UserModel user = new UserModel(email, passwordEncoder.encode(password));
        userRepository.save(user);
    }

    public UsersDTO getCurrentUser() {
        UserModel user = currentUserService.requireCurrentUser();
        return new UsersDTO(user.getId(), user.getEmail());
    }

    @Transactional
    public void deleteCurrentUser() {
        UserModel user = currentUserService.requireCurrentUser();
        for (ExpensesModel expense : expensesRepository.findAllByUser_Id(user.getId())) {
            expense.setUser(null);
            expense.setName("Deleted account expense");
            expense.setDescription("Anonymized after account deletion");
        }
        for (ExpenseRecurrenceModel recurrence : recurrenceRepository.findAllByUser_Id(user.getId())) {
            recurrence.setUser(null);
            recurrence.setName("Deleted account recurrence");
            recurrence.setDescription("Anonymized after account deletion");
            recurrence.setActive(false);
            recurrence.setFinished(true);
        }
        for (IncomeSourceModel source : incomeSourceRepository.findAllByUser_Id(user.getId())) {
            source.setUser(null);
            source.setName("Deleted account income source");
            source.setActive(false);
        }
        expensesRepository.flush();
        recurrenceRepository.flush();
        incomeSourceRepository.flush();
        userRepository.delete(user);
    }

}
