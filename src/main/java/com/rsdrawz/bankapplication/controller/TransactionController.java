package com.rsdrawz.bankapplication.controller;

import com.rsdrawz.bankapplication.dto.TransactionDto;
import com.rsdrawz.bankapplication.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService txService;

    @GetMapping("/{accountNo}")
    public Page<TransactionDto> history(@PathVariable String accountNo,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "timestamp") String sortBy) {
        return txService.history(accountNo, page, size, sortBy);
    }

    @GetMapping("/search")
    public Page<TransactionDto> search(@RequestParam(required = false) String type,
                                       @RequestParam(required = false) Double minAmount,
                                       @RequestParam(required = false) Double maxAmount,
                                       @RequestParam(required = false) String start,
                                       @RequestParam(required = false) String end,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(defaultValue = "timestamp") String sortBy) {

        LocalDateTime s = (start == null || start.isBlank()) ? null : LocalDateTime.parse(start);
        LocalDateTime e = (end == null || end.isBlank()) ? null : LocalDateTime.parse(end);

        return txService.search(type, minAmount, maxAmount, s, e, page, size, sortBy);
    }
}
