package com.nexusbank.backend.security.service;

import com.nexusbank.backend.security.config.JwtProperties;
import com.nexusbank.backend.security.model.CustomUserDetails;

import org.springframework.context.annotation.Bean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.oauth2.jose.jws
        .SignatureAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private final JwtProperties jwtProperties;

    public JwtService(
            JwtEncoder jwtEncoder,
            JwtProperties jwtProperties
    ) {

        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public String generateAccessToken(
            Authentication authentication
    ) {

        if (!authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails principal)) {

            throw new IllegalArgumentException(
                    "Verified customer identity required"
            );
        }

        Instant now = Instant.now();

        List<String> roles = authentication
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority ->
                        authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(jwtProperties.issuer())

                .subject(
                        principal.getUserId().toString()
                )

                .audience(
                        List.of(jwtProperties.audience())
                )

                .issuedAt(now)

                .expiresAt(
                        now.plus(
                                jwtProperties.accessTokenTtl()
                        )
                )

                .id(UUID.randomUUID().toString())

                .claim("roles", roles)

                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims
                )
        ).getTokenValue();
    }
}