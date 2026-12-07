package com.nexusbank.backend.auth.dto.response;

import com.nexusbank.backend.auth.enums.UserStatus;

import java.time.Instant;

public record RegisterResponse(

        Long userId,

        String email,

        UserStatus status,

        Instant createdAt,

        String message

) {}