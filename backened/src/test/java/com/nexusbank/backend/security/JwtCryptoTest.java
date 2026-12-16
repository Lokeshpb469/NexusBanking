package com.nexusbank.bakend.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws
        .SignatureAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

import java.security.interfaces.RSAPublicKey;
import java.security.interfaces.RSAPrivateKey;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class JwtCryptoTest {

    @Test
    void shouldSignAndVerifyJwt() throws Exception {

        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        KeyPair keyPair =
                generator.generateKeyPair();

        RSAPublicKey publicKey =
                (RSAPublicKey) keyPair.getPublic();

        RSAPrivateKey privateKey =
                (RSAPrivateKey) keyPair.getPrivate();

        RSAKey rsaKey =
                new RSAKey.Builder(publicKey)
                        .privateKey(privateKey)
                        .build();

        JwtEncoder encoder =
                new NimbusJwtEncoder(
                        new ImmutableJWKSet<>(
                                new JWKSet(rsaKey)
                        )
                );

        JwtDecoder decoder =
                NimbusJwtDecoder
                        .withPublicKey(publicKey)
                        .build();

        Instant now = Instant.now();

        JwtClaimsSet claims =
                JwtClaimsSet.builder()
                        .subject("1")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(900))
                        .build();

        JwsHeader header =
                JwsHeader.with(
                        SignatureAlgorithm.RS256
                ).build();

        String token = encoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims
                )
        ).getTokenValue();

        Jwt decoded = decoder.decode(token);

        assertEquals("1", decoded.getSubject());

        assertNotNull(decoded.getExpiresAt());
    }
}