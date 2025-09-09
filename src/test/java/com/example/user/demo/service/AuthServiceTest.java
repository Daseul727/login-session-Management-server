package com.example.user.demo.service;

import com.example.user.demo.entity.User;
import com.example.user.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthServiceTest {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceTest.class);
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private User testUser;
    
    @BeforeEach
    public void setUp() {
        // 테스트용 사용자 생성
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("testPassword123"));
        testUser = userRepository.save(testUser);
    }
    
    @Test
    public void testRegisterUser() {
        String email = "newuser@example.com";
        String password = "newPassword123";
        
        User registeredUser = authService.registerUser(email, password);
        
        assertNotNull(registeredUser);
        assertEquals(email, registeredUser.getEmail());
        assertTrue(passwordEncoder.matches(password, registeredUser.getPassword()));
        assertNotNull(registeredUser.getCreatedAt());
        assertNotNull(registeredUser.getUpdatedAt());
    }
    
    @Test
    public void testRegisterUserWithExistingEmail() {
        String existingEmail = "test@example.com";
        String password = "password123";
        
        assertThrows(RuntimeException.class, () -> {
            authService.registerUser(existingEmail, password);
        });
    }
    
    @Test
    public void testLoadUserByUsername() {
        UserDetails userDetails = authService.loadUserByUsername("test@example.com");
        
        assertNotNull(userDetails);
        assertEquals("test@example.com", userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
    }
    
    @Test
    public void testLoadUserByUsernameNotFound() {
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class, () -> {
            authService.loadUserByUsername("nonexistent@example.com");
        });
    }
    
    @Test
    public void testCreateRefreshToken() {
        String refreshToken = authService.createRefreshToken(testUser);
        
        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
    }
}
