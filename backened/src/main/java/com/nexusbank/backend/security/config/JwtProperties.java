package com.nexusbank.backend.security.config;

import org.springframework.boot.context.properties
        .ConfigurationProperties;
import org.springframework.core.io.Resource;

import java.time.Duration;

@ConfigurationProperties(
        prefix = "nexusbank.security.jwt"
)
public record JwtProperties(

        String issuer,

        String audience,

        Duration accessTokenTtl,

        Resource privateKey,

        Resource publicKey

) {}