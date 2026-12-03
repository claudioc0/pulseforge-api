package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.usecases.ports.AuthenticateUserInputPort;
import com.pulseforge.core.usecases.ports.AuthenticateUserInputPort.LoginCommand;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort.AuthResult;
import com.pulseforge.core.usecases.ports.RegisterUserInputPort.RegisterCommand;
import com.pulseforge.infrastructure.delivery.dto.AuthResponse;
import com.pulseforge.infrastructure.delivery.dto.LoginRequest;
import com.pulseforge.infrastructure.delivery.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Registro, login stateless JWT e acesso rápido à conta Demo para portfólio")
public class AuthController {

    private final RegisterUserInputPort registerUserInputPort;
    private final AuthenticateUserInputPort authenticateUserInputPort;

    public AuthController(
            RegisterUserInputPort registerUserInputPort,
            AuthenticateUserInputPort authenticateUserInputPort
    ) {
        this.registerUserInputPort = registerUserInputPort;
        this.authenticateUserInputPort = authenticateUserInputPort;
    }

    @PostMapping("/register")
    @Operation(summary = "Cria uma nova conta de atleta e emite token JWT")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        AuthResult result = registerUserInputPort.execute(
                new RegisterCommand(request.name(), request.email(), request.password())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthResponse.from(result));
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica um atleta existente por e-mail/senha e emite token JWT")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        AuthResult result = authenticateUserInputPort.execute(
                new LoginCommand(request.email(), request.password())
        );
        return ResponseEntity.ok(AuthResponse.from(result));
    }

    @PostMapping("/demo")
    @Operation(summary = "Acesso instantâneo em 1 clique à conta Demo populada para avaliação de portfólio")
    public ResponseEntity<AuthResponse> demoLogin() {
        AuthResult result = authenticateUserInputPort.authenticateDemoUser();
        return ResponseEntity.ok(AuthResponse.from(result));
    }
}
