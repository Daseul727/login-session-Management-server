package com.example.user.demo.service;

import com.example.user.demo.entity.RefreshToken;
import com.example.user.demo.entity.User;
import com.example.user.demo.repository.RefreshTokenRepository;
import com.example.user.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    public AuthService(UserRepository userRepository, 
                      RefreshTokenRepository refreshTokenRepository,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
    
    @Transactional
    public User registerUser(String email, String password) {
        //중복체크
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("User already exists with email: " + email);
        }
        
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        
        return userRepository.save(user);
    }
    
    @Transactional
    public String createRefreshToken(User user) {
        // 기존 리프레시 토큰이 있으면 삭제
        refreshTokenRepository.deleteByUser(user);
        
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7); // 7일 후 만료
        
        RefreshToken tokenEntity = new RefreshToken(refreshToken, user, expiresAt);
        refreshTokenRepository.save(tokenEntity);
        
        return refreshToken;
    }
    
    @Transactional
    public String refreshAccessToken(String refreshToken) {
        Optional<RefreshToken> tokenEntity = refreshTokenRepository.findByToken(refreshToken);

        //empty, 취소 혹은 만료되었을 경우
        if (tokenEntity.isEmpty() || tokenEntity.get().isRevoked() || tokenEntity.get().isExpired()) {
            throw new RuntimeException("Invalid or expired refresh token");
        }
        
        User user = tokenEntity.get().getUser();
        return jwtTokenProvider.generateAccessToken(user);
    }
    
    @Transactional
    public void logout(String refreshToken) {
        Optional<RefreshToken> tokenEntity = refreshTokenRepository.findByToken(refreshToken);
        if (tokenEntity.isPresent()) {
            refreshTokenRepository.delete(tokenEntity.get());
        }
    }
    
    @Transactional
    public void logoutAllSessions(User user) {
        refreshTokenRepository.revokeByUser(user);
    }
}
