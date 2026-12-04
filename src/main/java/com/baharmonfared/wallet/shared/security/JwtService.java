package com.baharmonfared.wallet.shared.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long accessTokenExpirationMs;

    public JwtService(
            @Value("${wallet.security.jwt.secret}") String secret,
            @Value("${wallet.security.jwt.access-token-expiration-ms}") long accessTokenExpirationMs)
    {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenExpirationMs = accessTokenExpirationMs;

    }

    public String generateAccessToken(UserDetails userDetails){
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + accessTokenExpirationMs);
        return Jwts.builder().subject(userDetails.getUsername())
                .issuedAt(issuedAt).expiration(expiration).signWith(secretKey, Jwts.SIG.HS256).compact();
    }

    public String extractUserName(String token){
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        Claims claims= extractAllClaims(token);
        return claims.getSubject().equals(userDetails.getUsername()) &&
                claims.getExpiration().after(new Date());
    }

    private Claims extractAllClaims(String token){
        return  Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
    }

    public long accessTokenExpirationsSeconds(){
        return  accessTokenExpirationMs / 1000;
    }

}
