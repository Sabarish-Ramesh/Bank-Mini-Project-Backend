package com.rsdrawz.bankapplication.controller;

import com.rsdrawz.bankapplication.dto.*;
import com.rsdrawz.bankapplication.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;



    @GetMapping("/customers")
    public List<CustomerDto> getAllCustomers() {
        return adminService.getAllCustomers();
    }

    @GetMapping("/accounts")
    public List<AccountDto> getAllAccounts() {
        return adminService.getAllAccounts();
    }

    @GetMapping("/transactions")
    public List<TransactionDto> getAllTransactions() {
        return adminService.getAllTransactions();
    }
}
