package com.nexusbank.backend.auth.service;

import com.nexusbank.backend.auth.dto.request.RegisterRequest;
import com.nexusbank.backend.auth.dto.response.RegisterResponse;

import com.nexusbank.backend.auth.entity.Role;
import com.nexusbank.backend.auth.entity.User;

import com.nexusbank.backend.auth.enums.RoleName;

import com.nexusbank.backend.auth.repository.RoleRepository;
import com.nexusbank.backend.auth.repository.UserRepository;

import com.nexusbank.backend.exception.DuplicateEmailException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {

        this.userRepository = userRepository;

        this.roleRepository = roleRepository;

        this.passwordEncoder = passwordEncoder;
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
}