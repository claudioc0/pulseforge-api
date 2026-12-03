package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.usecases.ports.RegisterUserInputPort.AuthResult;

public interface AuthenticateUserInputPort {

    AuthResult execute(LoginCommand command);

    AuthResult authenticateDemoUser();

    record LoginCommand(String email, String rawPassword) {}
}
