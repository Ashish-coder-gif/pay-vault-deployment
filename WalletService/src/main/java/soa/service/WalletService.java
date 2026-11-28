package soa.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import soa.model.Wallet;
import soa.repo.WalletRepo;

@Service
public class WalletService {

    private final WalletRepo walletRepo;

    public WalletService(WalletRepo walletRepo) {
        this.walletRepo = walletRepo;
    }

    // Create wallet
    @Transactional
    public Wallet createWallet(Long userId) {

        validateUserId(userId);

        Wallet existingWallet = walletRepo.findByUserId(userId);

        if (existingWallet != null) {
            return existingWallet;
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(new BigDecimal("0.00"));

        return walletRepo.save(wallet);
    }

    // Get wallet
    public Wallet getWallet(Long userId) {

        validateUserId(userId);

        Wallet wallet = walletRepo.findByUserId(userId);

        if (wallet == null) {
            throw new RuntimeException("Wallet not found");
        }

        return wallet;
    }

    // Get wallet with database locking
    private Wallet getLockedWallet(Long userId) {

        validateUserId(userId);

        Wallet wallet = walletRepo.findByUserIdForUpdate(userId);

        if (wallet == null) {
            throw new RuntimeException("Wallet not found");
        }

        return wallet;
    }

    // Add money
    @Transactional
    public Wallet addMoney(Long userId, BigDecimal amount) {

        amount = validateAmount(amount);

        Wallet wallet = getLockedWallet(userId);

        wallet.setBalance(
                wallet.getBalance().add(amount));

        return walletRepo.save(wallet);
    }

    // Debit money
    @Transactional
    public Wallet debit(Long userId, BigDecimal amount) {

        amount = validateAmount(amount);

        Wallet wallet = getLockedWallet(userId);

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(
                wallet.getBalance().subtract(amount));

        return walletRepo.save(wallet);
    }

    // Atomic money transfer
    @Transactional
    public void transferMoney(
            Long senderId,
            Long receiverId,
            BigDecimal amount) {

        validateUserId(senderId);
        validateUserId(receiverId);

        amount = validateAmount(amount);

        if (senderId.equals(receiverId)) {
            throw new RuntimeException(
                    "Sender and receiver cannot be the same");
        }

        // Lock wallets in consistent order
        // to reduce deadlock risk
        Long firstId = Math.min(senderId, receiverId);
        Long secondId = Math.max(senderId, receiverId);

        Wallet firstWallet = getLockedWallet(firstId);
        Wallet secondWallet = getLockedWallet(secondId);

        Wallet sender = senderId.equals(firstId)
                ? firstWallet : secondWallet;

        Wallet receiver = receiverId.equals(firstId)
                ? firstWallet : secondWallet;

        // Check sufficient balance
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // Debit sender
        sender.setBalance(
                sender.getBalance().subtract(amount));

        // Credit receiver
        receiver.setBalance(
                receiver.getBalance().add(amount));

        walletRepo.save(sender);
        walletRepo.save(receiver);
    }

    // Validate user ID
    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {
            throw new RuntimeException("Invalid user ID");
        }
    }

    // Validate monetary amount
    private BigDecimal validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new RuntimeException(
                    "Amount must be greater than zero");
        }

        try {
            amount = amount.setScale(
                    2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new RuntimeException(
                    "Amount cannot have more than two decimal places");
        }

        if (amount.precision() > 19) {
            throw new RuntimeException("Amount is too large");
        }

        return amount;
    }
}