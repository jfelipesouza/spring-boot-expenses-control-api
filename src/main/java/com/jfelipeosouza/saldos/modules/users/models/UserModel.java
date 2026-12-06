package com.jfelipeosouza.saldos.modules.users.models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;
import com.jfelipeosouza.saldos.modules.incomes.models.IncomeSourceModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 250)
    private String email;

    @Column(nullable = false, length = 250)
    private String password;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "user")
    private UserProfileModel profile;

    @OneToMany(mappedBy = "user")
    private List<ExpensesModel> expenses;

    @OneToMany(mappedBy = "user")
    private List<ExpenseRecurrenceModel> recurrences;

    @OneToMany(mappedBy = "user")
    private List<IncomeSourceModel> incomeSources;

    public UserModel(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
