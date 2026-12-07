package com.nexusbank.backend.auth.dto.request;

import com.nexusbank.backend.validation.ValidPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Password is required")
        @ValidPassword
        String password

) {

    @Override
    public String toString() {
        return "RegisterRequest[credentials=REDACTED]";
    }
}