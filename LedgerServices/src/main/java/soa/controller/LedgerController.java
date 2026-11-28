package soa.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.dto.LedgerRequest;
import soa.model.Ledger;
import soa.service.LedgerService;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    // Create debit and credit entries
    @PostMapping("/create")
    public ResponseEntity<List<Ledger>> createEntries(
            @RequestBody LedgerRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ledgerService.createEntries(request));
    }

    // Get all ledger entries
    @GetMapping
    public List<Ledger> getAllEntries() {
        return ledgerService.getAllEntries();
    }

    // Get user-wise ledger history
    @GetMapping("/user/{userId}")
    public List<Ledger> getUserEntries(
            @PathVariable Long userId) {

        return ledgerService.getUserEntries(userId);
    }

    // Get transaction-wise ledger history
    @GetMapping("/transaction/{transactionId}")
    public List<Ledger> getTransactionEntries(
            @PathVariable Long transactionId) {

        return ledgerService.getTransactionEntries(transactionId);
    }
}