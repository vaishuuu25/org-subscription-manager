package com.example.subscriptionmanager.security;


import com.example.subscriptionmanager.user.Role;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtUtilTest {
    JwtUtil jwtUtil=new JwtUtil("test-secret-key-for-unit-tests-only-1234567890",60);

    @Test
    void generateToken_whenUserIdGiven_returnsTokenWithThreeParts(){
        String token=jwtUtil.generateToken(123456L,1L, Role.MEMBER);
        String[] parts=token.split("\\.");
        assertEquals(3,parts.length);
    }

    @Test
    void extractUserId_whenTokenFromGenerateToken_returnsSameUserId(){
        String token=jwtUtil.generateToken(123456L,1L,Role.MEMBER);
        Long id=jwtUtil.extractUserId(token);
        assertEquals(123456,id);
    }

    @Test
    void extractUserId_whenTokenIsExpired_throwsException(){
        JwtUtil expiredJwtUtil=new JwtUtil("test-secret-key-for-unit-tests-only-1234567890",-60);
        String expiredToken=expiredJwtUtil.generateToken(123456L,1L,Role.MEMBER);
        assertThrows(ExpiredJwtException.class,()->{
            expiredJwtUtil.extractUserId(expiredToken);
        });
    }

    @Test
    void extractUserId_whenPayloadIsSwapped_throwsException(){
        String tokenA=jwtUtil.generateToken(123456L,1L,Role.MEMBER);
        String[] partsA=tokenA.split("\\.");
        String tokenB=jwtUtil.generateToken(999L,1L,Role.MEMBER);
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

    @Test
    void extractOrganisationId_whenTokenFromGenerateToken_returnsSameOrganisationId(){
        String token=jwtUtil.generateToken(123456L,7L,Role.MEMBER);
        Long organisation= jwtUtil.extractOrganisationId(token);
        assertEquals(7L,organisation);

    }

    @Test
    void extractRole_whenTokenFromGenerateToken_returnsSameRole(){
        String token=jwtUtil.generateToken(123456L,1L,Role.ADMIN);
        Role role= jwtUtil.extractRole(token);
        assertEquals(Role.ADMIN,role);
    }
}
