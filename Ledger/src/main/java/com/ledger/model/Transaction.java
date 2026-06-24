package com.ledger.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Transaction(
        String id,
        String accountId,
        TransactionType type,
        BigDecimal amount,
        String description,
        Instant timestamp
) {
    public enum TransactionType {
        DEPOSIT, WITHDRAWAL
    }
}
