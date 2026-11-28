package soa.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import soa.model.Transaction;
import soa.repo.TransactionRepo;

@Service
public class TransactionService {

    private final TransactionRepo transactionRepo;
    private final RestTemplate restTemplate;
    private final HttpServletRequest httpServletRequest;

    private static final Logger log =
            LoggerFactory.getLogger(TransactionService.class);

    @Value("${ledger.internal.secret}")
    private String ledgerInternalSecret;

    public TransactionService(
            TransactionRepo transactionRepo,
            RestTemplate restTemplate,
            HttpServletRequest httpServletRequest) {

        this.transactionRepo = transactionRepo;
        this.restTemplate = restTemplate;
        this.httpServletRequest = httpServletRequest;
    }

    // Transfer money between two users
    public Transaction transferMoney(
            Long senderId,
            Long receiverId,
            Double amount) {

        if (senderId == null || receiverId == null
                || senderId <= 0 || receiverId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid sender or receiver ID");
        }

        if (senderId.equals(receiverId)) {

            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same");
        }

        if (amount == null || !Double.isFinite(amount)
                || amount <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        BigDecimal transferAmount;

        try {

            transferAmount = BigDecimal.valueOf(amount)
                    .setScale(2, RoundingMode.UNNECESSARY);

        } catch (ArithmeticException e) {

            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places");
        }

        if (transferAmount.precision() > 19) {

            throw new IllegalArgumentException(
                    "Amount is too large");
        }

        String authorization =
                httpServletRequest.getHeader(
                        HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            throw new IllegalArgumentException(
                    "Missing or invalid Bearer token");
        }

        // Save pending transaction
        Transaction transaction = new Transaction();

        transaction.setSenderId(senderId);
        transaction.setReceiverId(receiverId);
        transaction.setAmount(amount);
        transaction.setStatus("PENDING");
        transaction.setCreatedAt(LocalDateTime.now());

        transaction = transactionRepo.save(transaction);

        try {

            String transferUrl =
                    "http://WalletService/api/wallet/transfer";

            HttpHeaders headers = new HttpHeaders();

            headers.set(
                    HttpHeaders.AUTHORIZATION,
                    authorization);

            headers.setContentType(
                    MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = Map.of(
                    "senderId", senderId,
                    "receiverId", receiverId,
                    "amount", transferAmount
            );

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            restTemplate.exchange(
                    transferUrl,
                    HttpMethod.POST,
                    request,
                    Object.class);

        } catch (HttpClientErrorException e) {

            transaction.setStatus("FAILED");
            transactionRepo.save(transaction);

            throw new RuntimeException(
                    "Transfer rejected by WalletService", e);

        } catch (Exception e) {

            transaction.setStatus("PENDING");
            transactionRepo.save(transaction);

            throw new RuntimeException(
                    "Transfer outcome requires verification", e);
        }

        // Mark transaction successful
        transaction.setStatus("SUCCESS");

        transaction = transactionRepo.save(transaction);

        // Automatically create ledger entries
        createLedgerEntries(transaction, transferAmount);

        return transaction;
    }

    // Send transaction details to LedgerService
    private void createLedgerEntries(
            Transaction transaction,
            BigDecimal amount) {

        try {

            String ledgerUrl =
                    "http://LedgerService/api/ledger/create";

            HttpHeaders headers = new HttpHeaders();

            headers.setContentType(
                    MediaType.APPLICATION_JSON);

            headers.set(
                    "X-Internal-Secret",
                    ledgerInternalSecret);

            Map<String, Object> requestBody = Map.of(
                    "transactionId", transaction.getId(),
                    "senderId", transaction.getSenderId(),
                    "receiverId", transaction.getReceiverId(),
                    "amount", amount
            );

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            restTemplate.exchange(
                    ledgerUrl,
                    HttpMethod.POST,
                    request,
                    Object.class);

            log.info(
                    "Ledger entries created for transaction {}",
                    transaction.getId());

        } catch (Exception e) {

            log.error(
                    "Ledger reconciliation required for transaction {}",
                    transaction.getId(), e);
        }
    }

    // Get all transactions
    public List<Transaction> getAllTransactions() {

        return transactionRepo.findAll();
    }

    // Get transaction by ID
    public Transaction getTransactionById(Long id) {

        return transactionRepo.findById(id).orElse(null);
    }
}