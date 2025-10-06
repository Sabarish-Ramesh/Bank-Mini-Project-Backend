package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.CreateCustomerRequest;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import com.rsdrawz.bankapplication.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock JwtUtil jwtUtil;
    @Mock CustomerRepository customerRepo;
    @Mock PasswordEncoder encoder;

    @InjectMocks AuthService service;

    @Test
    void login_ok_returnsToken() {
        var username = "u@bank.com";
        var password = "pw";

        // mock authentication result
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(auth.getPrincipal()).thenReturn(new User(username, "ENC", java.util.List.of()));

        var customer = Customer.builder().id(99L).email(username).role("ROLE_CUSTOMER").build();
        when(customerRepo.findByEmail(username)).thenReturn(Optional.of(customer));
        when(jwtUtil.generateToken(any(), eq(99L), eq("ROLE_CUSTOMER"))).thenReturn("JWT-TOKEN");

        ResponseEntity<Map<String,String>> resp = service.login(username, password);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).containsEntry("token", "JWT-TOKEN");
    }

    @Test
    void login_badCredentials_401() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        var resp = service.login("x@bank.com", "wrong");
        assertThat(resp.getStatusCodeValue()).isEqualTo(401);
        assertThat(resp.getBody()).containsEntry("error", "Invalid username or password");
    }

    @Test
    void register_ok_defaultRoleCustomer() {
        var req = new CreateCustomerRequest("User Name", "Chennai", "9876543210", "user@bank.com", "Strong@123");
        when(encoder.encode("Strong@123")).thenReturn("ENC");
        when(customerRepo.save(any(Customer.class)))
                .thenAnswer(inv -> {
                    Customer c = inv.getArgument(0);
                    c.setId(1L);
                    return c;
                });

        var dto = service.register(req);

        assertThat(dto.getName()).isEqualTo("User Name");
        assertThat(dto.getEmail()).isEqualTo("user@bank.com");
        assertThat(dto.getRole()).isEqualTo("ROLE_CUSTOMER");
        verify(customerRepo).save(any(Customer.class));
    }
}
