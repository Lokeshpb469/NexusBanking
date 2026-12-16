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
import com.nexusbank.backend.auth.dto.request.LoginRequest;
import com.nexusbank.backend.auth.dto.response.LoginResponse;

import com.nexusbank.backend.security.config.JwtProperties;
import com.nexusbank.backend.security.model.CustomUserDetails;

import com.nexusbank.backend.security.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Duration;
import java.util.List;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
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
    private AuthenticationManager authenticationManager;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @Mock
    private JwtProperties jwtProperties;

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

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest(
                "Customer@example.com",
                "NexusBankDemo@2026"
        );

        CustomUserDetails principal =
                mock(CustomUserDetails.class);

        when(principal.getUserId())
                .thenReturn(1L);

        when(principal.getUsername())
                .thenReturn("customer@example.com");


        Authentication authenticated =
                UsernamePasswordAuthenticationToken
                        .authenticated(
                                principal,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_CUSTOMER"
                                        )
                                )
                        );

        when(jwtService.generateAccessToken(authenticated))
                .thenReturn("mock-access-token");

        when(jwtProperties.accessTokenTtl())
                .thenReturn(Duration.ofMinutes(15));

        when(authenticationManager.authenticate(
                any(Authentication.class)
        )).thenReturn(authenticated);

        LoginResponse response =
                authService.login(request);

        assertEquals(1L, response.userId());

        assertEquals(
                "customer@example.com",
                response.email()
        );

        assertEquals(
                List.of("ROLE_CUSTOMER"),
                response.authorities()
        );

        verify(authenticationManager).authenticate(
                argThat(authentication ->
                        authentication.getName()
                                .equals("customer@example.com")
                                && !authentication.isAuthenticated()
                )
        );

        assertEquals(
                "mock-access-token",
                response.accessToken()
        );

        assertEquals(
                "Bearer",
                response.tokenType()
        );

        assertEquals(
                900L,
                response.expiresIn()
        );

        verify(jwtService)
                .generateAccessToken(authenticated);
    }

    @Test
    void shouldRejectInvalidCredentials() {

        LoginRequest request = new LoginRequest(
                "customer@example.com",
                "WrongPassword123"
        );

        verifyNoInteractions(jwtService);

        when(authenticationManager.authenticate(
                any(Authentication.class)
        )).thenThrow(
                new BadCredentialsException(
                        "Invalid credentials"
                )
        );

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );
    }

    @Test
    void shouldRejectPasswordExceedingByteLimit() {

        LoginRequest request = new LoginRequest(
                "customer@example.com",
                "é".repeat(37)
        );

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(authenticationManager);
    }
}