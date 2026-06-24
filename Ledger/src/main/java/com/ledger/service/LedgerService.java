package com.ledger.service;

import com.ledger.model.Transaction;
import com.ledger.model.Transaction.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Core ledger logic backed by an in-memory list.
 *
 * Assumptions:
 *  - Each account is identified by a caller-supplied accountId (any non-blank string).
 *  - Balance cannot go negative; a withdrawal exceeding the account balance is rejected.
 *  - Amount must be a positive value (> 0).
 *  - No persistence; all data is lost on restart.
 *  - Thread-safety is kept simple with synchronized methods (atomic ops not required per spec).
 */
@Service
public class LedgerService {

    private final List<Transaction> history = new ArrayList<>();

    public synchronized Transaction deposit(String accountId, BigDecimal amount, String description) {
        validateAccountId(accountId);
        validateAmount(amount);
        Transaction t = new Transaction(
                UUID.randomUUID().toString(),
                accountId,
                TransactionType.DEPOSIT,
                amount,
                description,
                Instant.now()
        );
        history.add(t);
        return t;
    }

    public synchronized Transaction withdraw(String accountId, BigDecimal amount, String description) {
        validateAccountId(accountId);
        validateAmount(amount);
        BigDecimal balance = getBalance(accountId);
        if (amount.compareTo(balance) > 0) {
            throw new IllegalStateException("Insufficient funds: balance is " + balance);
        }
        Transaction t = new Transaction(
                UUID.randomUUID().toString(),
                accountId,
                TransactionType.WITHDRAWAL,
                amount,
                description,
                Instant.now()
        );
        history.add(t);
        return t;
    }

    public List<Transaction> getHistory(String accountId) {
        return history.stream()
                .filter(t -> t.accountId().equals(accountId))
                .toList();
    }

    public BigDecimal getBalance(String accountId) {
        return history.stream()
                .filter(t -> t.accountId().equals(accountId))
                .map(t -> t.type() == TransactionType.DEPOSIT ? t.amount() : t.amount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateAccountId(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("Account ID must not be blank");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be a positive value");
        }
    }
}
