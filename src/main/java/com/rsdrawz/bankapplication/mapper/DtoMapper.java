package com.rsdrawz.bankapplication.mapper;

import com.rsdrawz.bankapplication.dto.*;
import com.rsdrawz.bankapplication.entity.*;

public class DtoMapper {

    public static CustomerDto toCustomerDto(Customer c) {
        return CustomerDto.builder()
                .customerId(c.getCustomerId())
                .name(c.getName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .address(c.getAddress())
                .role(c.getRole())
                .build();
    }

    public static AccountDto toAccountDto(Account a) {
        return AccountDto.builder()
                .accountNo(a.getAccountNo())
                .balance(a.getBalance())
                .accountType(a.getAccountType())
                .customerId(a.getCustomer().getCustomerId())
                .build();
    }

    public static TransactionDto toTransactionDto(Transaction t) {
        return TransactionDto.builder()
                .accountNo(t.getAccount().getAccountNo())
                .amount(t.getAmount())
                .type(t.getType())
                .timestamp(t.getTimestamp())
                .build();
    }
}
