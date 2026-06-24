package com.ledger;

import com.ledger.model.Transaction;
import com.ledger.model.Transaction.TransactionType;
import com.ledger.service.LedgerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LedgerApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private LedgerService service;

    // Each test uses a unique accountId (UUID) so tests are fully isolated
    // without needing to reset shared state between runs.

    private String url(String accountId, String path) {
        return "http://localhost:" + port + "/api/ledger/" + accountId + path;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void depositShouldReturnCreatedTransactionWithAccountId() {
        String accountId = "ACC-001";
        var req = new java.util.HashMap<String, Object>();
        req.put("amount", 500.00);
        req.put("description", "Salary");

        ResponseEntity<Transaction> response = rest.postForEntity(url(accountId, "/deposit"), req, Transaction.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(response.getBody().accountId()).isEqualTo(accountId);
        assertThat(response.getBody().id()).isNotNull();
    }

    @Test
    void withdrawShouldFailWhenInsufficientFunds() {
        String accountId = "ACC-EMPTY";
        var req = new java.util.HashMap<String, Object>();
        req.put("amount", 9_999_999.99);
        req.put("description", "Too much");

        ResponseEntity<String> response = rest.postForEntity(url(accountId, "/withdraw"), req, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Insufficient funds");
    }

    @Test
    void depositThenWithdrawShouldReflectCorrectBalance() {
        String accountId = "ACC-BAL-TEST";
        service.deposit(accountId, new BigDecimal("1000.00"), "Test deposit");
        service.withdraw(accountId, new BigDecimal("300.00"), "Test withdrawal");

        assertThat(service.getBalance(accountId)).isEqualByComparingTo(new BigDecimal("700.00"));
    }

    @Test
    void accountsShouldBeIsolated() {
        service.deposit("ACC-A", new BigDecimal("500.00"), "A deposit");
        service.deposit("ACC-B", new BigDecimal("200.00"), "B deposit");

        assertThat(service.getBalance("ACC-A")).isEqualByComparingTo(new BigDecimal("500.00"));
        assertThat(service.getBalance("ACC-B")).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(service.getHistory("ACC-A")).hasSize(1);
        assertThat(service.getHistory("ACC-B")).hasSize(1);
    }

    @Test
    void invalidAmountShouldReturnBadRequest() {
        var req = new java.util.HashMap<String, Object>();
        req.put("amount", -50.00);
        req.put("description", "Negative amount");

        ResponseEntity<String> response = rest.postForEntity(url("ACC-X", "/deposit"), req, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getBalanceShouldReturnOk() {
        ResponseEntity<String> response = rest.getForEntity(url("ACC-NEW", "/balance"), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("balance");
    }

    @Test
    void getTransactionsShouldReturnOk() {
        ResponseEntity<String> response = rest.getForEntity(url("ACC-NEW", "/transactions"), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void serviceRejectsNullAmount() {
        assertThatThrownBy(() -> service.deposit("ACC-001", null, "test"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }
}
