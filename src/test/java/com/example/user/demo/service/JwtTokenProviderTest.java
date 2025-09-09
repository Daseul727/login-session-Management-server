package com.example.user.demo.service;

import com.example.user.demo.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtTokenProviderTest {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private User testUser;
    
    @BeforeEach
    public void setUp() {
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("testPassword123"));
    }
    
    @Test
    public void testGenerateAccessToken() {
        String accessToken = jwtTokenProvider.generateAccessToken(testUser);
        
        assertNotNull(accessToken);
        assertFalse(accessToken.isEmpty());
        
        // 토큰에서 사용자명 추출 테스트
        String username = jwtTokenProvider.getUsernameFromToken(accessToken);
        assertEquals("test@example.com", username);
        
        // 토큰 유효성 검증
        assertTrue(jwtTokenProvider.validateToken(accessToken, testUser));
    }
    
    @Test
    public void testGenerateRefreshToken() {
        String refreshToken = jwtTokenProvider.generateRefreshToken(testUser);
        
        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        
        // 토큰에서 사용자명 추출 테스트
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        assertEquals("test@example.com", username);
        
        // 토큰 유효성 검증
        assertTrue(jwtTokenProvider.validateToken(refreshToken, testUser));
    }
    
    @Test
    public void testTokenValidation() {
        String accessToken = jwtTokenProvider.generateAccessToken(testUser);
        
        // 유효한 토큰 검증
        assertTrue(jwtTokenProvider.validateToken(accessToken));
        assertTrue(jwtTokenProvider.validateToken(accessToken, testUser));
        
        // 잘못된 토큰 검증
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
        assertFalse(jwtTokenProvider.validateToken(""));
        assertFalse(jwtTokenProvider.validateToken(null));
    }
    
    @Test
    public void testTokenExpiration() {
        String accessToken = jwtTokenProvider.generateAccessToken(testUser);
        
        // 토큰이 아직 만료되지 않았는지 확인
        assertFalse(jwtTokenProvider.isTokenExpired(accessToken));
        
        // 만료 시간이 설정되었는지 확인
        assertNotNull(jwtTokenProvider.getExpirationDateFromToken(accessToken));
    }
    
    @Test
    public void testDifferentUsersGenerateDifferentTokens() {
        User anotherUser = new User();
        anotherUser.setEmail("another@example.com");
        anotherUser.setPassword(passwordEncoder.encode("anotherPassword123"));
        
        String token1 = jwtTokenProvider.generateAccessToken(testUser);
        String token2 = jwtTokenProvider.generateAccessToken(anotherUser);
        
        assertNotEquals(token1, token2);
        
        // 각 토큰은 해당 사용자와만 매치
        assertTrue(jwtTokenProvider.validateToken(token1, testUser));
        assertTrue(jwtTokenProvider.validateToken(token2, anotherUser));
        
        // 교차 매치는 실패
        assertFalse(jwtTokenProvider.validateToken(token1, anotherUser));
        assertFalse(jwtTokenProvider.validateToken(token2, testUser));
    }
}
