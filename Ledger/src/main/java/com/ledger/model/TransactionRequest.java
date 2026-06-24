package com.ledger.model;

import java.math.BigDecimal;

/**
 * Incoming request body for deposit and withdrawal operations.
 * Assumption: description is optional.
 */
public record TransactionRequest(BigDecimal amount, String description) {}
