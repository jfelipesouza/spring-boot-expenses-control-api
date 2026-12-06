package com.jfelipeosouza.saldos.modules.users.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
public class UserProfileModel {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @MapsId
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    @Column(nullable = false, length = 250)
    private String name;

    @Column(length = 250)
    private String occupation;

    @Column(length = 50)
    private String gender;

    @Column(nullable = false, length = 3)
    private String currency = "BRL";

    
    private LocalDate birthday;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public UserProfileModel(
        UserModel user,
        String name,
        String occupation,
        String gender,
        String currency,
        LocalDate birthday
    ) {
        this.user = user;
        this.name = name;
        this.occupation = occupation;
        this.gender = gender;
        this.currency = currency == null ? "BRL" : currency;
        this.birthday = birthday;
    }
}
