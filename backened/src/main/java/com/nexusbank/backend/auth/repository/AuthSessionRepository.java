package com.nexusbank.backend.auth.repository;

import com.nexusbank.backend.auth.entity.AuthSession;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepository
        extends JpaRepository<AuthSession, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM AuthSession s
        WHERE s.id = :sessionId
    """)
    Optional<AuthSession> findByIdForUpdate(
            @Param("sessionId") UUID sessionId
    );
}