package com.nexusbank.backend.auth.service;

import com.nexusbank.backend.auth.dto.request.RegisterRequest;
import com.nexusbank.backend.auth.dto.response.RegisterResponse;

import com.nexusbank.backend.auth.entity.Role;
import com.nexusbank.backend.auth.entity.User;

import com.nexusbank.backend.auth.enums.RoleName;
import com.nexusbank.backend.auth.enums.UserStatus;

import com.nexusbank.backend.auth.repository.RoleRepository;
import com.nexusbank.backend.auth.repository.UserRepository;

import com.nexusbank.backend.exception.DuplicateEmailException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "Customer@example.com",
                "NexusBankDemo@2026"
        );

        Role customerRole =
                new Role(RoleName.CUSTOMER);

        when(userRepository.existsByEmail(
                "customer@example.com"
        )).thenReturn(false);

        when(roleRepository.findByName(
                RoleName.CUSTOMER
        )).thenReturn(Optional.of(customerRole));

        when(passwordEncoder.encode(
                request.password()
        )).thenReturn("mock-password-hash");

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        RegisterResponse response =
                authService.register(request);

        assertEquals(
                "customer@example.com",
                response.email()
        );

        assertEquals(
                UserStatus.PENDING_VERIFICATION,
                response.status()
        );

        verify(passwordEncoder)
                .encode(request.password());

        verify(userRepository).saveAndFlush(
                argThat(user ->
                        user.getPasswordHash()
                                .equals("mock-password-hash")
                                && user.getRoles()
                                .contains(customerRole)
                )
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {

        RegisterRequest request = new RegisterRequest(
                "customer@example.com",
                "NexusBankDemo@2026"
        );

        when(userRepository.existsByEmail(
                request.email()
        )).thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(passwordEncoder);

        verify(userRepository, never())
                .saveAndFlush(any(User.class));
    }
}