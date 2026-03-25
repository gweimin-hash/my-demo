package com.sunshine.banking.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StatementDTO (TransactionType transactionType, BigDecimal amount, String description, LocalDateTime createdAt) {}