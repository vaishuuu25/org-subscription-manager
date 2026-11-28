package com.example.subscriptionmanager.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JwtUtilTest {
    JwtUtil jwtUtil=new JwtUtil("test-secret-key-for-unit-tests-only-1234567890");

    @Test
    void generateToken_whenUserIdGiven_returnsTokenWithThreeParts(){
        String token=jwtUtil.generateToken(123456L);
        String[] parts=token.split("\\.");
        assertEquals(3,parts.length);
    }

    @Test
    void extractUserId_whenTokenFromGenerateToken_returnsSameUserId(){
        String token=jwtUtil.generateToken(123456L);
        Long id=jwtUtil.extractUserId(token);
        assertEquals(123456,id);
    }
}
