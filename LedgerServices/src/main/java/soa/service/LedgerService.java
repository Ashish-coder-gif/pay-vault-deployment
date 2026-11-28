package soa.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import soa.dto.LedgerRequest;
import soa.model.Ledger;
import soa.repo.LedgerRepo;

@Service
public class LedgerService {

    private final LedgerRepo ledgerRepo;

    public LedgerService(LedgerRepo ledgerRepo) {
        this.ledgerRepo = ledgerRepo;
    }

    // Create debit and credit entries
    @Transactional
    public List<Ledger> createEntries(LedgerRequest request) {

        if (request.getTransactionId() == null
                || request.getTransactionId() <= 0
                || request.getSenderId() == null
                || request.getSenderId() <= 0
                || request.getReceiverId() == null
                || request.getReceiverId() <= 0) {

            throw new IllegalArgumentException("Invalid IDs");
        }

        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same");
        }

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        try {
            amount = amount.setScale(
                    2, RoundingMode.UNNECESSARY);

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places");
        }

        if (amount.precision() > 19) {
            throw new IllegalArgumentException(
                    "Amount is too large");
        }

        Long transactionId = request.getTransactionId();

        // Prevent duplicate ledger entries
        if (ledgerRepo.existsByTransactionId(transactionId)) {
            throw new IllegalStateException(
                    "Ledger entries already exist");
        }

        // Sender debit entry
        Ledger debit = new Ledger(
                transactionId,
                request.getSenderId(),
                "DEBIT",
                amount);

        // Receiver credit entry
        Ledger credit = new Ledger(
                transactionId,
                request.getReceiverId(),
                "CREDIT",
                amount);

        return ledgerRepo.saveAll(List.of(debit, credit));
    }

    // Get all ledger entries
    public List<Ledger> getAllEntries() {
        return ledgerRepo.findAllByOrderByCreatedAtDesc();
    }

    // Get user-wise ledger history
    public List<Ledger> getUserEntries(Long userId) {
        return ledgerRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Get transaction-wise ledger history
    public List<Ledger> getTransactionEntries(Long transactionId) {
        return ledgerRepo.findByTransactionId(transactionId);
    }
}