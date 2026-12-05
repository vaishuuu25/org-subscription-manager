package com.example.subscriptionmanager.security;

import com.example.subscriptionmanager.user.Role;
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
    public String generateToken(Long userId,Long organisationId,Role role){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject(String.valueOf(userId))
                .claim("organisationId",organisationId)
                .claim("role", role.name())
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

    public Long extractOrganisationId(String token){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Jws<Claims> parsed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        Long organisationId=parsed.getPayload().get("organisationId",Long.class);
        return organisationId;
    }

    public Role extractRole(String token){
        SecretKey key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Jws<Claims> parsed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        String roleText=parsed.getPayload().get("role", String.class);
        return Role.valueOf(roleText);
    }
}
