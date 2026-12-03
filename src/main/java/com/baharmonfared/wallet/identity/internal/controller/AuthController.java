package com.baharmonfared.wallet.identity.internal.controller;


import com.baharmonfared.wallet.identity.internal.dto.RegisterRequest;
import com.baharmonfared.wallet.identity.internal.dto.RegisterResponse;
import com.baharmonfared.wallet.identity.internal.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegistrationService registrationService;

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
}
