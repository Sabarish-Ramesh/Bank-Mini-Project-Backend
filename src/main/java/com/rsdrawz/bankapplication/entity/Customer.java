package com.rsdrawz.bankapplication.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String customerId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 120)
    private String address;

    @Column(nullable = false, length = 15)
    private String phone;

    @Email
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    @Pattern(regexp = "ROLE_ADMIN|ROLE_CUSTOMER", message = "Role must be either ROLE_ADMIN or ROLE_CUSTOMER")
    private String role;

    @Column(nullable = false, length = 200)
    private String password; // BCrypt

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Account> accounts = new ArrayList<>();
}
