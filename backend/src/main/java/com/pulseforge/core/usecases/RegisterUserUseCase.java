package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.EmailAlreadyExistsException;
import com.pulseforge.core.domain.User;
import com.pulseforge.core.domain.WorkoutValidationException;
import com.pulseforge.core.usecases.ports.PasswordHasher;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort;
import com.pulseforge.core.usecases.ports.TokenProvider;
import com.pulseforge.core.usecases.ports.UserRepository;

import java.util.Objects;

public final class RegisterUserUseCase implements RegisterUserInputPort {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public RegisterUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider
    ) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenProvider = Objects.requireNonNull(tokenProvider);
    }

    @Override
    public AuthResult execute(RegisterCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (command.rawPassword() == null || command.rawPassword().length() < 6) {
            throw new WorkoutValidationException("Password must be at least 6 characters long");
        }

        String normalizedEmail = User.normalizeEmail(command.email());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        String passwordHash = passwordHasher.hash(command.rawPassword());
        User created = User.create(command.name(), normalizedEmail, passwordHash);
        User saved = userRepository.save(created);

        return new AuthResult(saved, tokenProvider.issueToken(saved));
    }
}
