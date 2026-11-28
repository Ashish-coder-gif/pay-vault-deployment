
package soa.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import soa.model.Transaction;

@Repository
public interface TransactionRepo
        extends JpaRepository<Transaction, Long> {

}
