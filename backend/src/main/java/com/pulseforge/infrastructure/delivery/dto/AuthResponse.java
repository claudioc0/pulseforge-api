package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.core.domain.User;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort.AuthResult;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        Instant expiresAt,
        UserProfileResponse user
) {
    public static AuthResponse from(AuthResult result) {
        User u = result.user();
        return new AuthResponse(
                result.token().accessToken(),
                result.token().expiresAt(),
                new UserProfileResponse(u.getId(), u.getName(), u.getEmail())
        );
    }

    public record UserProfileResponse(
            UUID id,
            String name,
            String email
    ) {}
}
