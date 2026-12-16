package com.nexusbank.backend.security.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.boot.context.properties
        .EnableConfigurationProperties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.converter
        .RsaKeyConverters;

import org.springframework.security.oauth2.core
        .DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core
        .OAuth2TokenValidator;

import org.springframework.security.oauth2.jose.jws
        .SignatureAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import java.io.IOException;
import java.io.InputStream;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    @Bean
    public RSAPublicKey rsaPublicKey(
            JwtProperties properties
    ) throws IOException {

        try (InputStream input =
                     properties.publicKey().getInputStream()) {

            return RsaKeyConverters.x509()
                    .convert(input);
        }
    }

    @Bean
    public RSAPrivateKey rsaPrivateKey(
            JwtProperties properties
    ) throws IOException {

        try (InputStream input =
                     properties.privateKey().getInputStream()) {

            return RsaKeyConverters.pkcs8()
                    .convert(input);
        }
    }

    @Bean
    public JwtEncoder jwtEncoder(
            RSAPublicKey publicKey,
            RSAPrivateKey privateKey
    ) {

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        JWKSource<SecurityContext> jwkSource =
                new ImmutableJWKSet<>(
                        new JWKSet(rsaKey)
                );

        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(
            RSAPublicKey publicKey,
            JwtProperties properties
    ) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withPublicKey(publicKey)
                        .signatureAlgorithm(
                                SignatureAlgorithm.RS256
                        )
                        .build();

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(
                        properties.issuer()
                );

        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<java.util.List<String>>(
                        JwtClaimNames.AUD,
                        audience -> audience != null
                                && audience.contains(
                                properties.audience()
                        )
                );

        OAuth2TokenValidator<Jwt> expirationRequired =
                new JwtClaimValidator<java.time.Instant>(
                        JwtClaimNames.EXP,
                        java.util.Objects::nonNull
                );

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        expirationRequired
                )
        );

        return decoder;
    }
}