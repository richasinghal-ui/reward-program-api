package com.rewards.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Rewards transaction entity
 * */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    @Positive(message = "Customer ID must be a positive integer.")
    private int customerId;
    @NotBlank(message = "Customer name must not be blank.")
    private String customerName;
    @Positive(message = "Transaction amount must be greater than zero.")
    private double amount;
    @NotNull(message = "Transaction date is required.")
    private LocalDateTime transactionDate;
}
