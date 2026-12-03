package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.User;

import java.time.Instant;

public interface TokenProvider {

    AuthToken issueToken(User user);

    record AuthToken(String accessToken, Instant expiresAt) {}
}
