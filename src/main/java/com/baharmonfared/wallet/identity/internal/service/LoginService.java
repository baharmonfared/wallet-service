package com.baharmonfared.wallet.identity.internal.service;


import com.baharmonfared.wallet.identity.internal.dto.LoginRequest;
import com.baharmonfared.wallet.identity.internal.dto.LoginResponse;
import com.baharmonfared.wallet.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AuthenticationManager manager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request){
        String normalizeEmail = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = manager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizeEmail, request.password()));
        UserDetails userDetails =(UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        String accessToken = jwtService.generateAccessToken(userDetails);
        return new LoginResponse(
                accessToken, "Bearer", jwtService.accessTokenExpirationsSeconds()
        );

    }

}
