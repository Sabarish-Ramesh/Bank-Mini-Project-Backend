package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.CreateCustomerRequest;
import com.rsdrawz.bankapplication.dto.CustomerDto;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import com.rsdrawz.bankapplication.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomerRepository customerRepo;
    private final PasswordEncoder encoder;

    public ResponseEntity<Map<String, String>> login(String username, String password) {
        try {
            //check the user is authenticated or not ->if valid returning Authentication object
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
            //retrieving the identity of the currently authenticated user
            UserDetails user = (UserDetails) auth.getPrincipal();
            var customer = customerRepo.findByEmail(username).orElseThrow();
            String token = jwtUtil.generateToken(user,customer.getId(),customer.getRole());
            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
    }

    public CustomerDto register(CreateCustomerRequest c) {
        String generatedCustomerId = "CUST" + System.currentTimeMillis();
        //like a new obj creation for Customer entity
        var customer = Customer.builder()
                .customerId(generatedCustomerId)
                .name(c.getName())
                .address(c.getAddress())
                .phone(c.getPhone())
                .email(c.getEmail())
                .role("ROLE_CUSTOMER")  // always CUSTOMER by default
                .password(encoder.encode(c.getPassword()))
                .build();

        var saved = customerRepo.save(customer);
        return DtoMapper.toCustomerDto(saved);
    }
}
