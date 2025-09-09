package com.example.user.demo.service;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PasswordEncodingTest {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordEncodingTest.class);
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Test
    public void testPasswordHashing() {
        logger.info("=== 비밀번호 해싱 테스트 시작 ===");
        
        String rawPassword = "testPassword123";
        logger.info("원본 비밀번호: {}", rawPassword);
        
        String hashedPassword = passwordEncoder.encode(rawPassword);
        logger.info("해시된 비밀번호: {}", hashedPassword);
        
        // 해시된 비밀번호가 원본과 다르다는 것을 확인
        assertNotEquals(rawPassword, hashedPassword);
        logger.info("✓ 해시된 비밀번호가 원본과 다름");
        
        // 해시된 비밀번호가 null이 아니고 비어있지 않다는 것을 확인
        assertNotNull(hashedPassword);
        assertFalse(hashedPassword.isEmpty());
        logger.info("✓ 해시된 비밀번호가 유효함");
        
        // 같은 비밀번호로 여러 번 해시해도 다른 결과가 나온다는 것을 확인 (salt 사용)
        String hashedPassword2 = passwordEncoder.encode(rawPassword);
        assertNotEquals(hashedPassword, hashedPassword2);
        logger.info("✓ 같은 비밀번호로 해시해도 다른 결과 (Salt 사용)");
        
        // 원본 비밀번호가 해시된 비밀번호와 매치되는지 확인
        assertTrue(passwordEncoder.matches(rawPassword, hashedPassword));
        assertTrue(passwordEncoder.matches(rawPassword, hashedPassword2));
        logger.info("✓ 원본 비밀번호가 해시된 비밀번호와 매치됨");
        
        // 잘못된 비밀번호는 매치되지 않는지 확인
        assertFalse(passwordEncoder.matches("wrongPassword", hashedPassword));
        logger.info("✓ 잘못된 비밀번호는 매치되지 않음");
        
        logger.info("=== 비밀번호 해싱 테스트 완료 ===");
    }
    
    @Test
    public void testPasswordHashingWithDifferentPasswords() {
        String password1 = "password1";
        String password2 = "password2";
        
        String hashedPassword1 = passwordEncoder.encode(password1);
        String hashedPassword2 = passwordEncoder.encode(password2);
        
        // 다른 비밀번호는 다른 해시를 생성
        assertNotEquals(hashedPassword1, hashedPassword2);
        
        // 각각의 비밀번호는 올바르게 매치
        assertTrue(passwordEncoder.matches(password1, hashedPassword1));
        assertTrue(passwordEncoder.matches(password2, hashedPassword2));
        
        // 교차 매치는 실패
        assertFalse(passwordEncoder.matches(password1, hashedPassword2));
        assertFalse(passwordEncoder.matches(password2, hashedPassword1));
    }
}
