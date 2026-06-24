package com.ledger.controller;

import com.ledger.model.Transaction;
import com.ledger.model.TransactionRequest;
import com.ledger.service.LedgerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ledger/{accountId}")
public class LedgerController {

    private final LedgerService service;

    public LedgerController(LedgerService service) {
        this.service = service;
    }

    /** Record a deposit for the given account. */
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@PathVariable String accountId,
                                     @RequestBody TransactionRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.deposit(accountId, request.amount(), request.description()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Record a withdrawal for the given account. Returns 400 if funds are insufficient. */
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable String accountId,
                                      @RequestBody TransactionRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.withdraw(accountId, request.amount(), request.description()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** View transaction history for the given account, oldest first. */
    @GetMapping("/transactions")
    public List<Transaction> getTransactions(@PathVariable String accountId) {
        return service.getHistory(accountId);
    }

    /** View current balance for the given account. */
    @GetMapping("/balance")
    public Map<String, BigDecimal> getBalance(@PathVariable String accountId) {
        return Map.of("balance", service.getBalance(accountId));
    }
}
