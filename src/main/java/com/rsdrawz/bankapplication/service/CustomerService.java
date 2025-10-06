package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.CreateCustomerRequest;
import com.rsdrawz.bankapplication.dto.CustomerDto;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.exception.ResourceNotFoundException;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repo;
    private final PasswordEncoder encoder;

//    public CustomerDto register(CreateCustomerRequest req) {
//        var c = Customer.builder()
//                .customerId(req.getCustomerId())
//                .name(req.getName())
//                .address(req.getAddress())
//                .phone(req.getPhone())
//                .email(req.getEmail())
//                .password(encoder.encode(req.getPassword()))
//                .build();
//        return DtoMapper.toCustomerDto(repo.save(c));
//    }

    public Customer getByCustomerId(String customerId) {
        return repo.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
    }
}
