package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.TransactionDto;
import com.rsdrawz.bankapplication.entity.Account;
import com.rsdrawz.bankapplication.entity.Transaction;
import com.rsdrawz.bankapplication.exception.ResourceNotFoundException;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.repository.AccountRepository;
import com.rsdrawz.bankapplication.repository.TransactionRepository;
import com.rsdrawz.bankapplication.specification.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository txRepo;
    private final AccountRepository accountRepo;
    private final com.rsdrawz.bankapplication.repository.CustomerRepository customerRepo;

    private Authentication auth() { return SecurityContextHolder.getContext().getAuthentication(); }
    private String currentEmail() { return auth().getName(); }
    private boolean isAdmin() { return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")); }
    private Long currentUid() { return customerRepo.findByEmail(currentEmail()).orElseThrow().getId(); } // simple & consistent


    public Transaction record(Account acc, String type, Double amount, Long customerId) {
        var tx = Transaction.builder()
                .account(acc)
                .type(type)
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .customerId(customerId)
                .build();
        return txRepo.save(tx);
    }


    public Page<TransactionDto> history(String accountNo, int page, int size, String sortBy) {
        var pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        var account = accountRepo.findByAccountNo(accountNo)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNo));

        if (!isAdmin() && !account.getCustomer().getEmail().equals(currentEmail())) {
            throw new org.springframework.security.access.AccessDeniedException("Not allowed");
        }

        return txRepo.findByAccount_AccountNo(accountNo, pageable).map(DtoMapper::toTransactionDto);
    }


    public Page<TransactionDto> search(String type, Double minAmount, Double maxAmount,
                                       LocalDateTime start, LocalDateTime end,
                                       int page, int size, String sortBy) {
        var pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());

        Specification<Transaction> spec = Specification
                .where(TransactionSpecification.hasType(type))
                .and(TransactionSpecification.amountBetween(minAmount, maxAmount))
                .and(TransactionSpecification.dateBetween(start, end));

        if (!isAdmin()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("customerId"), currentUid()));
        }

        return txRepo.findAll(spec, pageable).map(DtoMapper::toTransactionDto);
    }

}
