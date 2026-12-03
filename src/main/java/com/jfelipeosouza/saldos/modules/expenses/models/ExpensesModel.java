package com.jfelipeosouza.saldos.modules.expenses.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.UpdateTimestamp;

import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "expenses")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpensesModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "expenses_id")
    private UUID expensesId;

    @Column(nullable = false, length = 250)
    private String description;

    @Column(nullable = false, length = 250)
    private String name;

    @Column(nullable = false, length = 30)
    private String value;

    @Formula("CAST(value AS NUMERIC)")
    private BigDecimal numericValue;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "pay_date")
    private LocalDate payDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExpenseStatus status = ExpenseStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserModel user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurrence_id")
    private ExpenseRecurrenceModel recurrence;

    @Column(name = "recurrence_occurrence")
    private Integer recurrenceOccurrence;
}
