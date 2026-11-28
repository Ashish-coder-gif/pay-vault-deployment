package soa.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Ledger;

public interface LedgerRepo extends JpaRepository<Ledger, Long> {

    List<Ledger> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Ledger> findByTransactionId(Long transactionId);

    boolean existsByTransactionId(Long transactionId);

    List<Ledger> findAllByOrderByCreatedAtDesc();
}