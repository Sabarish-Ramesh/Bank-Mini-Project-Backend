package com.rsdrawz.bankapplication.controller;

import com.rsdrawz.bankapplication.dto.*;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody AuthRequest req) {
        return authService.login(req.getUsername(), req.getPassword());
    }

    @PostMapping("/register")
    public CustomerDto register(@Valid @RequestBody CreateCustomerRequest c) {
        return authService.register(c);
    }
}
