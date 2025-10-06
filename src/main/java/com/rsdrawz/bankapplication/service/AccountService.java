package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.AccountDto;
import com.rsdrawz.bankapplication.dto.CreateAccountRequest;
import com.rsdrawz.bankapplication.entity.Account;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.exception.ResourceNotFoundException;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.repository.AccountRepository;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepo;
    private final CustomerRepository customerRepo;
    private final TransactionService transactionService; // to record deposit/withdraw txns


    private Authentication auth() { return SecurityContextHolder.getContext().getAuthentication(); }
    private String currentEmail() { return auth().getName(); }
    private boolean isAdmin() { return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")); }


    private String generateAccountNo() {
        return "ACC" + System.currentTimeMillis();
    }

    private Customer currentCustomer() {
        return customerRepo.findByEmail(currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found for current user"));
    }

    private Account ensureOwnership(Account acc) {
        if (isAdmin()) return acc;
        String ownerEmail = acc.getCustomer().getEmail();
        if (!ownerEmail.equals(currentEmail())) {
            throw new AccessDeniedException("You cannot access this account");
        }
        return acc;
    }

    @Transactional
    public AccountDto createForCurrentUser(CreateAccountRequest req) {
        if (req.getInitialBalance() == null || req.getInitialBalance() <= 0) {
            throw new IllegalArgumentException("Initial balance must be greater than 0");
        }
        var customer = currentCustomer();

        var acc = Account.builder()
                .accountNo(generateAccountNo())
                .balance(req.getInitialBalance())
                .accountType(req.getAccountType())
                .customer(customer)
                .build();

        var saved = accountRepo.save(acc);

        // record an opening deposit transaction only if > 0
        if (req.getInitialBalance() != null && req.getInitialBalance() > 0) {
            transactionService.record(saved, "Deposit", req.getInitialBalance(), customer.getId());
        }

        return DtoMapper.toAccountDto(saved);
    }

    public Account getByAccountNoEnforced(String accountNo) {
        var acc = accountRepo.findByAccountNo(accountNo)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNo));
        return ensureOwnership(acc);
    }

    @Transactional
    public Account depositToSelf(String accountNo, Double amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        var acc = getByAccountNoEnforced(accountNo);
        acc.setBalance(acc.getBalance() + amount);
        transactionService.record(acc, "Deposit", amount, acc.getCustomer().getId());
        return acc;
    }

    @Transactional
    public Account withdraw(String accountNo, Double amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        var acc = getByAccountNoEnforced(accountNo);
        if (acc.getBalance() < amount) {
            throw new com.rsdrawz.bankapplication.exception.InsufficientFundsException("Insufficient balance");
        }
        acc.setBalance(acc.getBalance() - amount);
        transactionService.record(acc, "Withdrawal", amount, acc.getCustomer().getId());
        return acc;
    }

    @Transactional
    public void transfer(String fromAccountNo, String toAccountNo, Double amount) {

        if (fromAccountNo.equals(toAccountNo)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        var fromAcc = getByAccountNoEnforced(fromAccountNo); // sender must be owner
        var toAcc = accountRepo.findByAccountNo(toAccountNo)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));

        if(amount<=0){
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (fromAcc.getBalance() < amount) {
            throw new com.rsdrawz.bankapplication.exception.InsufficientFundsException("Insufficient balance");
        }

        // debit sender
        fromAcc.setBalance(fromAcc.getBalance() - amount);
        transactionService.record(fromAcc, "Transfer-Out", amount, fromAcc.getCustomer().getId());

        // credit receiver
        toAcc.setBalance(toAcc.getBalance() + amount);
        transactionService.record(toAcc, "Transfer-In", amount, toAcc.getCustomer().getId());

        accountRepo.save(fromAcc);
        accountRepo.save(toAcc);
    }


}
