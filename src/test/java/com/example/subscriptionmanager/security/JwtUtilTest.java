package com.example.subscriptionmanager.security;


import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtUtilTest {
    JwtUtil jwtUtil=new JwtUtil("test-secret-key-for-unit-tests-only-1234567890",60);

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

    @Test
    void extractUserId_whenTokenIsExpired_throwsException(){
        JwtUtil expiredJwtUtil=new JwtUtil("test-secret-key-for-unit-tests-only-1234567890",-60);
        String expiredToken=expiredJwtUtil.generateToken(123456L);
        assertThrows(ExpiredJwtException.class,()->{
            expiredJwtUtil.extractUserId(expiredToken);
        });
    }

    @Test
    void extractUserId_whenPayloadIsSwapped_throwsException(){
        String tokenA=jwtUtil.generateToken(123456L);
        String[] partsA=tokenA.split("\\.");
        String tokenB=jwtUtil.generateToken(999L);
        String[] partsB=tokenB.split("\\.");

        String forgedToken=String.join(".",partsA[0],partsB[1],partsA[2]);

        assertThrows(io.jsonwebtoken.security.SignatureException.class,
                ()->{
                    jwtUtil.extractUserId(forgedToken);
                });
    }

    @Test
    void extractUserId_whenTokenIsMalformed_throwsException(){
        String malformedToken="adbc123";
        assertThrows(MalformedJwtException.class,
                ()->{
                    jwtUtil.extractUserId(malformedToken);
                });
    }
}
