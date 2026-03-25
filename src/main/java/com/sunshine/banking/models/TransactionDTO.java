package com.sunshine.banking.models;

import com.sunshine.banking.validators.ValidateTransaction;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidateTransaction
public class TransactionDTO {
    @NotBlank(message = "Account ID required")
    private Long sourceAccountId;

    @NotBlank
    private TransactionType transactionType;

    private Long targetAccountId;

    @Positive
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    private String description;
}
