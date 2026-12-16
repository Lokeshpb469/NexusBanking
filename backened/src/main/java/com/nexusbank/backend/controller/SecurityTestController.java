package com.nexusbank.backend.controller;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/secure")
public class SecurityTestController {

    @GetMapping("/profile")
    public Map<String, Object> profile(

            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {

        return Map.of(
                "userId", Objects.requireNonNull(jwt.getSubject()),

                "issuer", Objects.requireNonNull(jwt.getClaimAsString("iss")),

                "authorities", authentication
                        .getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList(),

                "message",
                "JWT authentication successful"
        );
    }

    @GetMapping("/admin/test")
    public Map<String, String> adminTest() {

        return Map.of(
                "message",
                "Administrator access granted"
        );
    }
}