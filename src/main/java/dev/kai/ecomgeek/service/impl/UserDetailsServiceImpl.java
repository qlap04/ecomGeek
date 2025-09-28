package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.model.User;
import dev.kai.ecomgeek.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);

        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Get authorities from role
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() != null && user.getRole().getPrivileges() != null) {
            authorities = user.getRole().getPrivileges().stream()
                    .map(privilege -> new SimpleGrantedAuthority(privilege.name()))
                    .collect(Collectors.toList());
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())    // Username = email
                .password(user.getPassword()) // Encrypted password
                .authorities(authorities)     // List Authoprities
                .disabled(Boolean.TRUE.equals(user.getIsDeleted()))
                .build();
    }
}
