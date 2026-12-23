package com.nexusbank.backend.auth.entity;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AuthSession session;

    @Column(
            name = "token_hash",
            nullable = false,
            unique = true,
            length = 64,
            updatable = false
    )
    private String tokenHash;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private Instant createdAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    public RefreshToken(
            AuthSession session,
            String tokenHash,
            Instant createdAt
    ) {
        this.session = session;
        this.tokenHash = tokenHash;
        this.createdAt = createdAt;
    }

    public boolean isConsumed() {

        return consumedAt != null;
    }

    public void consume(Instant now) {

        if (isConsumed()) {
            throw new IllegalStateException(
                    "Refresh token already consumed"
            );
        }

        consumedAt = now;
    }
}