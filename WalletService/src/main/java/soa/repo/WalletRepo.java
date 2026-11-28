package soa.repo;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import soa.model.Wallet;

public interface WalletRepo extends JpaRepository<Wallet, Long> {

    // Find wallet normally
    Wallet findByUserId(Long userId);

    // Find and lock wallet during balance updates
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.userId = :userId")
    Wallet findByUserIdForUpdate(
            @Param("userId") Long userId);
}