package com.pulseforge.infrastructure.security;

import com.pulseforge.core.domain.User;
import com.pulseforge.core.usecases.ports.TokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class NimbusJwtTokenProviderAdapter implements TokenProvider {

    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public NimbusJwtTokenProviderAdapter(
            JwtEncoder jwtEncoder,
            @Value("${pulseforge.security.jwt-expiration-seconds:86400}") long expirationSeconds
    ) {
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    @Override
    public AuthToken issueToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("pulseforge-api")
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("name", user.getName())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();

        String tokenValue = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthToken(tokenValue, expiresAt);
    }
}
