package com.baharmonfared.wallet.identity.internal.controller;


import com.baharmonfared.wallet.identity.internal.dto.LoginRequest;
import com.baharmonfared.wallet.identity.internal.dto.LoginResponse;
import com.baharmonfared.wallet.identity.internal.dto.RegisterRequest;
import com.baharmonfared.wallet.identity.internal.dto.RegisterResponse;
import com.baharmonfared.wallet.identity.internal.service.LoginService;
import com.baharmonfared.wallet.identity.internal.service.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;

    @Operation(summary = "register a new user")
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request){
        Long userId = registrationService.register(request.email(),
                                                   request.phoneNumber(),
                                                   request.password());
        RegisterResponse response = new RegisterResponse(
                userId,
                "user registered successful"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Login and Get access Token")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        LoginResponse response= loginService.login(request);
        return ResponseEntity.ok(response);
    }
}
