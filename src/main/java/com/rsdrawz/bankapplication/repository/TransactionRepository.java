// repository/TransactionRepository.java
package com.rsdrawz.bankapplication.repository;

import com.rsdrawz.bankapplication.entity.Transaction;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    Page<Transaction> findByAccount_AccountNo(String accountNo, Pageable pageable);
}
