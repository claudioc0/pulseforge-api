package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);

    Optional<User> findByEmail(String normalizedEmail);

    Optional<User> findById(UUID id);

    boolean existsByEmail(String normalizedEmail);
}
