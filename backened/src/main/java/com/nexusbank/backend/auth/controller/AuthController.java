package com.nexusbank.backend.auth.controller;

import com.nexusbank.backend.auth.dto.request.RegisterRequest;
import com.nexusbank.backend.auth.dto.response.RegisterResponse;

import com.nexusbank.backend.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nexusbank.backend.auth.dto.request.LoginRequest;
import com.nexusbank.backend.auth.dto.response.LoginResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(

            @Valid
            @RequestBody
            RegisterRequest request

    ) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(

            @Valid
            @RequestBody
            LoginRequest request

    ) {

        LoginResponse response =
                authService.login(request);

        return ResponseEntity.ok(response);
    }
}