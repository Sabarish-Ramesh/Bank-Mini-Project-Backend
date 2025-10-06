package com.rsdrawz.bankapplication.seeder;

import com.rsdrawz.bankapplication.entity.*;
import com.rsdrawz.bankapplication.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CustomerRepository customerRepo;
    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        if (customerRepo.count() > 0) {
            System.out.println("Seeder: data exists, skipping");
            return;
        }

        var c = Customer.builder()
                .customerId("CUST1001")
                .name("Sabarish")
                .email("sabari@bank.com")
                .phone("9999999999")
                .address("Chennai")
                .role("ROLE_ADMIN")
                .password(encoder.encode("rsdrawz"))
                .build();
        customerRepo.save(c);

        var a1 = Account.builder().accountNo("ACC001").balance(1000.0).accountType("SAVINGS").customer(c).build();
        var a2 = Account.builder().accountNo("ACC002").balance(5000.0).accountType("CURRENT").customer(c).build();
        accountRepo.save(a1);
        accountRepo.save(a2);

        txRepo.save(Transaction.builder().account(a1).type("Deposit").amount(1000.0).timestamp(LocalDateTime.now().minusDays(2)).customerId(c.getId()).build());
        txRepo.save(Transaction.builder().account(a1).type("Withdrawal").amount(200.0).timestamp(LocalDateTime.now().minusDays(1)).customerId(c.getId()).build());
        txRepo.save(Transaction.builder().account(a2).type("Deposit").amount(5000.0).timestamp(LocalDateTime.now().minusHours(5)).customerId(c.getId()).build());

        System.out.println("Seeder: demo data added");
    }
}
