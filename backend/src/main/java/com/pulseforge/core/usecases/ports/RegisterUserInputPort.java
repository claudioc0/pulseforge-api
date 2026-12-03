package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.User;
import com.pulseforge.core.usecases.ports.TokenProvider.AuthToken;

public interface RegisterUserInputPort {

    AuthResult execute(RegisterCommand command);

    record RegisterCommand(String name, String email, String rawPassword) {}

    record AuthResult(User user, AuthToken token) {}
}
