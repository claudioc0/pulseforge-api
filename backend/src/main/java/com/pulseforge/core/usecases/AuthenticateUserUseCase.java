package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.AuthenticationException;
import com.pulseforge.core.domain.User;
import com.pulseforge.core.usecases.ports.AuthenticateUserInputPort;
import com.pulseforge.core.usecases.ports.PasswordHasher;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort.AuthResult;
import com.pulseforge.core.usecases.ports.TokenProvider;
import com.pulseforge.core.usecases.ports.UserRepository;

import java.time.Instant;
import java.util.Objects;

public final class AuthenticateUserUseCase implements AuthenticateUserInputPort {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthenticateUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider
    ) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenProvider = Objects.requireNonNull(tokenProvider);
    }

    @Override
    public AuthResult execute(LoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        String normalizedEmail = User.normalizeEmail(command.email());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (command.rawPassword() == null || !passwordHasher.matches(command.rawPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }

        return new AuthResult(user, tokenProvider.issueToken(user));
    }

    @Override
    public AuthResult authenticateDemoUser() {
        User demoUser = userRepository.findById(User.DEMO_USER_ID)
                .or(() -> userRepository.findByEmail(User.DEMO_USER_EMAIL))
                .orElseGet(() -> {
                    User fallback = User.reconstitute(
                            User.DEMO_USER_ID,
                            "Demo Athlete",
                            User.DEMO_USER_EMAIL,
                            passwordHasher.hash("demo123"),
                            Instant.now()
                    );
                    return userRepository.save(fallback);
                });

        return new AuthResult(demoUser, tokenProvider.issueToken(demoUser));
    }
}
