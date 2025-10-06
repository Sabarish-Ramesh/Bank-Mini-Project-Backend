package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.*;
import com.rsdrawz.bankapplication.entity.*;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final CustomerRepository customerRepo;
    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;

    public List<CustomerDto> getAllCustomers() {
        return customerRepo.findAll()
                .stream()
                .map(DtoMapper::toCustomerDto)
                .collect(Collectors.toList());
    }

    public List<AccountDto> getAllAccounts() {
        return accountRepo.findAll()
                .stream()
                .map(DtoMapper::toAccountDto)
                .collect(Collectors.toList());
    }

    public List<TransactionDto> getAllTransactions() {
        return txRepo.findAll()
                .stream()
                .map(DtoMapper::toTransactionDto)
                .collect(Collectors.toList());
    }
}
