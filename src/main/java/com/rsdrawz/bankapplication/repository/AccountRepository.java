// repository/AccountRepository.java
package com.rsdrawz.bankapplication.repository;

import com.rsdrawz.bankapplication.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNo(String accountNo);
}
