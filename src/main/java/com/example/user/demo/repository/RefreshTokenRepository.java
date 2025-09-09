package com.example.user.demo.repository;

import com.example.user.demo.entity.RefreshToken;
import com.example.user.demo.entity.User;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.querydsl.jpa.impl.JPAUpdateClause;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.example.user.demo.entity.QRefreshToken.refreshToken;

@Repository
public class RefreshTokenRepository {
    
    @Autowired
    private JPAQueryFactory queryFactory;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public Optional<RefreshToken> findByToken(String token) {
        RefreshToken result = queryFactory
                .selectFrom(refreshToken)
                .where(refreshToken.token.eq(token))
                .fetchOne();
        
        return Optional.ofNullable(result);
    }

    //여러기기에서 로그인 한 경우 해당 user 의 모든 token 삭제
    public void deleteByUser(User user) {
        queryFactory
                .delete(refreshToken)
                .where(refreshToken.user.eq(user))
                .execute();
    }
    
    public void deleteExpiredTokens(LocalDateTime now) {
        queryFactory
                .delete(refreshToken)
                .where(refreshToken.expiresAt.lt(now))
                .execute();
    }
    
    public void revokeByUser(User user) {
        queryFactory
                .update(refreshToken)
                .set(refreshToken.isRevoked, true)
                .where(refreshToken.user.eq(user))
                .execute();
    }
    
    public List<RefreshToken> findByUser(User user) {
        return queryFactory
                .selectFrom(refreshToken)
                .where(refreshToken.user.eq(user))
                .fetch();
    }
    
    public long countByUser(User user) {
        return queryFactory
                .selectFrom(refreshToken)
                .where(refreshToken.user.eq(user))
                .fetchCount();
    }
    
    public List<RefreshToken> findExpiredTokens(LocalDateTime now) {
        return queryFactory
                .selectFrom(refreshToken)
                .where(refreshToken.expiresAt.lt(now))
                .fetch();
    }
    
    public List<RefreshToken> findRevokedTokens() {
        return queryFactory
                .selectFrom(refreshToken)
                .where(refreshToken.isRevoked.eq(true))
                .fetch();
    }
    
    @Transactional
    public RefreshToken save(RefreshToken refreshToken) {
        if (refreshToken.getId() == null) {
            entityManager.persist(refreshToken);
        } else {
            entityManager.merge(refreshToken);
        }
        return refreshToken;
    }
    
    @Transactional
    //특정 token 만 삭제
    public void delete(RefreshToken refreshToken) {
        entityManager.remove(refreshToken);
    }
    
    public Optional<RefreshToken> findById(Long id) {
        RefreshToken result = entityManager.find(RefreshToken.class, id);
        return Optional.ofNullable(result);
    }
    
    public List<RefreshToken> findAll() {
        return queryFactory
                .selectFrom(refreshToken)
                .fetch();
    }
    
    public long count() {
        return queryFactory
                .selectFrom(refreshToken)
                .fetchCount();
    }
}
