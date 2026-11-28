package soa.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.model.Wallet;
import soa.service.WalletService;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Create wallet
    @PostMapping("/create/{userId}")
    public Wallet createWallet(@PathVariable Long userId) {
        return walletService.createWallet(userId);
    }

    // Get wallet
    @GetMapping("/{userId}")
    public Wallet getWallet(@PathVariable Long userId) {
        return walletService.getWallet(userId);
    }

    // Add money
    @PostMapping("/add/{userId}")
    public Wallet addMoney(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount) {

        return walletService.addMoney(userId, amount);
    }

    // Debit money
    @PostMapping("/debit/{userId}")
    public Wallet debitWallet(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount) {

        return walletService.debit(userId, amount);
    }

    // Atomic money transfer
    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transferMoney(
            @RequestBody TransferRequest request) {

        walletService.transferMoney(
                request.getSenderId(),
                request.getReceiverId(),
                request.getAmount());

        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Money transferred successfully",
                "senderId", request.getSenderId(),
                "receiverId", request.getReceiverId(),
                "amount", request.getAmount()
        ));
    }

    // Transfer request DTO
    public static class TransferRequest {

        private Long senderId;
        private Long receiverId;
        private BigDecimal amount;

        public Long getSenderId() {
            return senderId;
        }

        public void setSenderId(Long senderId) {
            this.senderId = senderId;
        }

        public Long getReceiverId() {
            return receiverId;
        }

        public void setReceiverId(Long receiverId) {
            this.receiverId = receiverId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}