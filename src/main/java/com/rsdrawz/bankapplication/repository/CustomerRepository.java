// repository/CustomerRepository.java
package com.rsdrawz.bankapplication.repository;

import com.rsdrawz.bankapplication.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCustomerId(String customerId);
    Optional<Customer> findByEmail(String email);
}
