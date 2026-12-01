package com.example.subscriptionmanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final String secret;
    private final int lifetimeMinutes;


    public JwtUtil(@Value("${jwt.secret}") String secret,@Value("${jwt.lifetime-minutes}") int lifetimeMinutes){
        this.secret= secret;
        this.lifetimeMinutes=lifetimeMinutes;
    }
    public String generateToken(Long userId){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject(String.valueOf(userId))
                .expiration(
                        new Date(System.currentTimeMillis() + ( lifetimeMinutes * 60 * 1000 )))
                                .signWith(key).compact();
    }

    public Long extractUserId(String token){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Jws<Claims> parsed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        String subject=parsed.getPayload().getSubject();
        return Long.parseLong(subject);

    }
}
