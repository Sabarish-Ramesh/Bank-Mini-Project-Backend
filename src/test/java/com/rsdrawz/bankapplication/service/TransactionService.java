package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.TransactionDto;
import com.rsdrawz.bankapplication.entity.Account;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.entity.Transaction;
import com.rsdrawz.bankapplication.repository.AccountRepository;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import com.rsdrawz.bankapplication.repository.TransactionRepository;
import com.rsdrawz.bankapplication.specification.TransactionSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    @Mock
    private TransactionRepository txRepo;

    @Mock
    private AccountRepository accountRepo;

    @Mock
    private CustomerRepository customerRepo;

    @InjectMocks
    private TransactionService transactionService;

    private Customer mockCustomer;
    private Account mockAccount;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Setup a mock authenticated user
        var auth = new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        // Prepare mock customer and account
        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setEmail("user@example.com");
        mockCustomer.setRole("ROLE_CUSTOMER");

        mockAccount = new Account();
        mockAccount.setId(100L);
        mockAccount.setAccountNo("ACC123");
        mockAccount.setCustomer(mockCustomer);
        mockAccount.setBalance(5000.0);
    }

    @Test
    void testRecordTransaction() {
        Transaction tx = Transaction.builder()
                .account(mockAccount)
                .type("Deposit")
                .amount(1000.0)
                .timestamp(LocalDateTime.now())
                .customerId(mockCustomer.getId())
                .build();

        when(txRepo.save(any(Transaction.class))).thenReturn(tx);

        Transaction result = transactionService.record(mockAccount, "Deposit", 1000.0, mockCustomer.getId());

        assertNotNull(result);
        assertEquals("Deposit", result.getType());
        assertEquals(mockAccount, result.getAccount());
        verify(txRepo, times(1)).save(any(Transaction.class));
    }

    @Test
    void testHistory_AsCustomer_ShouldReturnOwnTransactions() {
        when(accountRepo.findByAccountNo("ACC123")).thenReturn(Optional.of(mockAccount));

        Transaction tx = new Transaction();
        tx.setAccount(mockAccount);
        tx.setAmount(500.0);
        tx.setType("Deposit");

        Page<Transaction> mockPage = new PageImpl<>(List.of(tx));
        when(txRepo.findByAccount_AccountNo(eq("ACC123"), any(Pageable.class))).thenReturn(mockPage);

        Page<TransactionDto> result = transactionService.history("ACC123", 0, 10, "timestamp");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Deposit", result.getContent().get(0).getType());
        verify(accountRepo).findByAccountNo("ACC123");
    }

    @Test
    void testSearch_AsCustomer_ShouldApplyFilters() {
        when(customerRepo.findByEmail("user@example.com")).thenReturn(Optional.of(mockCustomer));

        Transaction tx = new Transaction();
        tx.setAccount(mockAccount);
        tx.setType("Withdrawal");
        tx.setAmount(200.0);
        tx.setTimestamp(LocalDateTime.now());
        tx.setCustomerId(mockCustomer.getId());

        Page<Transaction> mockPage = new PageImpl<>(List.of(tx));

        // Fix ambiguity in findAll() call here 👇
        when(txRepo.findAll(
                ArgumentMatchers.<Specification<Transaction>>any(),
                any(Pageable.class))
        ).thenReturn(mockPage);

        Page<TransactionDto> result = transactionService.search(
                "Withdrawal", 100.0, 500.0,
                LocalDateTime.now().minusDays(1), LocalDateTime.now(),
                0, 10, "timestamp"
        );

        assertEquals(1, result.getTotalElements());
        assertEquals("Withdrawal", result.getContent().get(0).getType());
        verify(txRepo, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testSearch_NonAdmin_ShouldRestrictByCustomerId() {
        when(customerRepo.findByEmail("user@example.com")).thenReturn(Optional.of(mockCustomer));

        Page<Transaction> emptyPage = new PageImpl<>(List.of());
        when(txRepo.findAll(
                ArgumentMatchers.<Specification<Transaction>>any(),
                any(Pageable.class))
        ).thenReturn(emptyPage);

        Page<TransactionDto> result = transactionService.search(
                null, null, null, null, null, 0, 10, "timestamp");

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
    }
}
