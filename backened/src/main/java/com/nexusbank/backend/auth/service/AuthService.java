package com.nexusbank.backend.auth.service;

import com.nexusbank.backend.auth.dto.request.RegisterRequest;
import com.nexusbank.backend.auth.dto.response.RegisterResponse;

import com.nexusbank.backend.auth.entity.Role;
import com.nexusbank.backend.auth.entity.User;

import com.nexusbank.backend.auth.enums.RoleName;

import com.nexusbank.backend.auth.repository.RoleRepository;
import com.nexusbank.backend.auth.repository.UserRepository;

import com.nexusbank.backend.exception.DuplicateEmailException;
import com.nexusbank.backend.security.service.JwtService;
import com.nexusbank.backend.security.config.JwtProperties;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.nexusbank.backend.auth.dto.request.LoginRequest;
import com.nexusbank.backend.auth.dto.response.LoginResponse;

import com.nexusbank.backend.security.model.CustomUserDetails;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final JwtProperties jwtProperties;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {

        this.userRepository = userRepository;

        this.roleRepository = roleRepository;

        this.passwordEncoder = passwordEncoder;

        this.authenticationManager = authenticationManager;

        this.jwtService = jwtService;

        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public RegisterResponse register(
            RegisterRequest request
    ) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateEmailException(
                    "Email is already registered"
            );
        }

        Role customerRole = roleRepository
                .findByName(RoleName.CUSTOMER)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Default customer role is missing"
                        )
                );

        String passwordHash = passwordEncoder
                .encode(request.password());

        User user = new User(email, passwordHash);

        user.addRole(customerRole);

        User savedUser = userRepository
                .saveAndFlush(user);

        return new RegisterResponse(

                savedUser.getId(),

                savedUser.getEmail(),

                savedUser.getStatus(),

                savedUser.getCreatedAt(),

                "Registration successful. "
                        + "Email verification is required."
        );
    }
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        int passwordBytes = request.password()
                .getBytes(StandardCharsets.UTF_8)
                .length;

        if (passwordBytes > 72) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken
                        .unauthenticated(
                                email,
                                request.password()
                        );

        Authentication authentication =
                authenticationManager.authenticate(
                        authenticationRequest
                );

        CustomUserDetails principal =
                (CustomUserDetails)
                        authentication.getPrincipal();

        String accessToken =
                jwtService.generateAccessToken(
                        authentication
                );

        return new LoginResponse(

                principal.getUserId(),

                principal.getUsername(),

                authentication.getAuthorities()
                        .stream()
                        .map(authority ->
                                authority.getAuthority())
                        .toList(),

                accessToken,

                "Bearer",

                jwtProperties.accessTokenTtl()
                        .toSeconds(),

                "Login successful"
        );
    }
}