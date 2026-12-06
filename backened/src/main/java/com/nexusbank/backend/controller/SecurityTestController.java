package com.nexusbank.backend.controller;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SecurityTestController {

    @GetMapping("/secure/profile")
    public Map<String, Object> profile(
            Authentication authentication
    ) {

        return Map.of(
                "email", authentication.getName(),
                "authorities", authentication
                        .getAuthorities()
                        .stream()
                        .map(authority ->
                                authority.getAuthority()
                        )
                        .toList()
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