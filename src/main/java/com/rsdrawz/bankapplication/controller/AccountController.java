package com.rsdrawz.bankapplication.controller;

import com.rsdrawz.bankapplication.dto.AccountDto;
import com.rsdrawz.bankapplication.dto.CreateAccountRequest;
import com.rsdrawz.bankapplication.dto.TransferRequest;
import com.rsdrawz.bankapplication.mapper.DtoMapper;
import com.rsdrawz.bankapplication.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Validated
public class AccountController {

    private final AccountService accountService;


    @PostMapping
    public AccountDto createAccount(@Valid @RequestBody CreateAccountRequest req) {
        return accountService.createForCurrentUser(req);
    }

    // view an account (ownership enforced in service)
    @GetMapping("/{accountNo}")
    public AccountDto getAccount(@PathVariable String accountNo) {
        return DtoMapper.toAccountDto(accountService.getByAccountNoEnforced(accountNo));
    }

    @PostMapping("/{accountNo}/deposit")
    public AccountDto depositToSelf(@PathVariable String accountNo, @RequestParam @Positive(message = "Amount must be > 0")Double amount) {
        return DtoMapper.toAccountDto(accountService.depositToSelf(accountNo, amount));
    }

    @PostMapping("/{accountNo}/withdraw")
    public AccountDto withdraw(@PathVariable String accountNo, @RequestParam @Positive(message = "Amount must be > 0") Double amount) {
        return DtoMapper.toAccountDto(accountService.withdraw(accountNo, amount));
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferRequest req) {
        accountService.transfer(req.getFromAccountNo(), req.getToAccountNo(), req.getAmount());
        return ResponseEntity.ok("Transfer successful from " + req.getFromAccountNo() +
                " to " + req.getToAccountNo() +
                " of amount " + req.getAmount());
    }

}
