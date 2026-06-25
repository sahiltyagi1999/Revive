package com.refurb.ecommerce.auth.service;

import com.refurb.ecommerce.auth.domain.UserAccount;
import com.refurb.ecommerce.auth.dto.AuthDtos.*;
import com.refurb.ecommerce.auth.repository.UserRepository;
import com.refurb.ecommerce.auth.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("email already registered");
        }
        UserAccount user = users.save(new UserAccount(email, passwordEncoder.encode(request.password()), request.fullName()));
        return new AuthResponse(jwtService.issue(user), profile(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = users.findByEmail(request.email().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("invalid credentials");
        }
        return new AuthResponse(jwtService.issue(user), profile(user));
    }

    public UserProfile profile(UserAccount user) {
        return new UserProfile(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name(), user.getCreatedAt());
    }
}

