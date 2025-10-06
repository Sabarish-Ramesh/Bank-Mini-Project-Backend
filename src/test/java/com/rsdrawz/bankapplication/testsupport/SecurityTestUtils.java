package com.rsdrawz.bankapplication.testsupport;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

public final class SecurityTestUtils {
    private SecurityTestUtils(){}

    public static void setAuth(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                email,
                "N/A",
                List.of(new SimpleGrantedAuthority(role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    public static void clearAuth() {
        SecurityContextHolder.clearContext();
    }
}
