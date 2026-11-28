package com.example.subscriptionmanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class JwtUtil {

    private final String secret;

    public JwtUtil(String secret){
        this.secret= secret;
    }
    public String generateToken(Long userId){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject(String.valueOf(userId)).signWith(key).compact();
    }

    public Long extractUserId(String token){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Jws<Claims> parsed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        String subject=parsed.getPayload().getSubject();
        return Long.parseLong(subject);

    }
}
