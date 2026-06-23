package com.babysitter.platform.dto.auth;

import com.babysitter.platform.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String phoneNumber,
        @NotNull UserRole role
    ) {
    }

    public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
    ) {
    }

    public record RefreshTokenRequest(
        @NotBlank String refreshToken
    ) {
    }

    public record AuthResponse(
        String token,
        String refreshToken,
        UserRole role,
        String name,
        String userId
    ) {
    }
}
