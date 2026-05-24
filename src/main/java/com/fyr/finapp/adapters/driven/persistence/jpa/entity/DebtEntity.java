package com.fyr.finapp.adapters.driven.persistence.jpa.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@Entity
@Table(name = "debts")
public class DebtEntity {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "direction", nullable = false, length = 20)
    private String direction;

    @NotNull
    @Column(name = "counterparty", nullable = false)
    private String counterparty;

    @NotNull
    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "note")
    private String note;

    @NotNull
    @Column(name = "original_amount", nullable = false)
    private Long originalAmount;

    @NotNull
    @Column(name = "outstanding_amount", nullable = false)
    private Long outstandingAmount;

    @NotNull
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @NotNull
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private AccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initial_transaction_id")
    private TransactionEntity initialTransaction;

    @PrePersist
    public void prePersist() {
        var now = OffsetDateTime.now();
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
