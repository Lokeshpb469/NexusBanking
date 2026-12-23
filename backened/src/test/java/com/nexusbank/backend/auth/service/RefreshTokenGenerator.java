package com.nexusbank.backend.auth.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenGeneratorTest {

    private final RefreshTokenGenerator generator =
            new RefreshTokenGenerator();

    @Test
    void shouldGenerateRandomTokens() {

        String token1 = generator.generate();
        String token2 = generator.generate();

        assertNotEquals(token1, token2);

        assertEquals(43, token1.length());

        assertTrue(
                token1.matches("[A-Za-z0-9_-]{43}")
        );
    }

    @Test
    void shouldGenerateConsistentHash() {

        String token = generator.generate();

        String hash1 = generator.hash(token);
        String hash2 = generator.hash(token);

        assertEquals(hash1, hash2);

        assertEquals(64, hash1.length());
    }

    @Test
    void shouldProduceDifferentHashes() {

        String hash1 = generator.hash("sample-token-one");

        String hash2 = generator.hash("sample-token-two");

        assertNotEquals(hash1, hash2);
    }
}