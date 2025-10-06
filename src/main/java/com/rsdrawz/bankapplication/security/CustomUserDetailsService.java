package com.rsdrawz.bankapplication.security;

import com.rsdrawz.bankapplication.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final CustomerRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var c = repo.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new User(c.getEmail(), c.getPassword(), Set.of(new SimpleGrantedAuthority(c.getRole())));
    }
}
