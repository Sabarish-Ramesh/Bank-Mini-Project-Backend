package com.rsdrawz.bankapplication.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity @Table(name = "transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "account_id")
    private Account account;

    @Column(name = "transaction_type", nullable = false, length = 20)
    private String type; // Deposit / Withdrawal / Transfer-In / Transfer-Out

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;
}
