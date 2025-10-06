package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.entity.Account;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.entity.Transaction;
import com.rsdrawz.bankapplication.repository.AccountRepository;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import com.rsdrawz.bankapplication.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock CustomerRepository customerRepo;
    @Mock AccountRepository accountRepo;
    @Mock TransactionRepository txRepo;

    @InjectMocks AdminService service;

    @Test
    void getAllCustomers_mapsDto() {
        when(customerRepo.findAll()).thenReturn(List.of(
                Customer.builder().customerId("C1").name("N1").email("e1").phone("p1").address("a1").role("ROLE_CUSTOMER").build()
        ));
        var list = service.getAllCustomers();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getCustomerId()).isEqualTo("C1");
    }

    @Test
    void getAllAccounts_mapsDto() {
        when(accountRepo.findAll()).thenReturn(List.of(
                Account.builder().accountNo("ACC1").balance(100.0).accountType("SAVINGS")
                        .customer(Customer.builder().customerId("C1").build()).build()
        ));
        var list = service.getAllAccounts();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getAccountNo()).isEqualTo("ACC1");
    }

    @Test
    void getAllTransactions_mapsDto() {
        when(txRepo.findAll()).thenReturn(List.of(
                Transaction.builder()
                        .account(Account.builder().accountNo("ACC1").build())
                        .timestamp(LocalDateTime.now())
                        .type("Deposit").amount(50.0).customerId(10L).build()
        ));
        var list = service.getAllTransactions();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getType()).isEqualTo("Deposit");
    }
}
