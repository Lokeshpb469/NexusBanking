package com.nexusbank.backend.auth.dto.response;

import java.util.List;

public record LoginResponse(

        Long userId,

        String email,

        List<String> authorities,

        String accessToken,

        String tokenType,

        long expiresIn,

        String message

) {

    @Override
    public String toString() {

        return "LoginResponse[token=REDACTED]";
    }
}