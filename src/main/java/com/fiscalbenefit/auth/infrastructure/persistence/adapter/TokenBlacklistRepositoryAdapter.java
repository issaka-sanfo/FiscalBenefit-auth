package com.fiscalbenefit.auth.infrastructure.persistence.adapter;

import com.fiscalbenefit.auth.domain.port.TokenBlacklistRepository;
import com.fiscalbenefit.auth.infrastructure.persistence.entity.BlacklistedTokenJpaEntity;
import com.fiscalbenefit.auth.infrastructure.persistence.repository.BlacklistedTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class TokenBlacklistRepositoryAdapter implements TokenBlacklistRepository {

    private final BlacklistedTokenJpaRepository jpaRepository;

    public TokenBlacklistRepositoryAdapter(BlacklistedTokenJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void blacklist(String tokenJti, LocalDateTime expiresAt) {
        BlacklistedTokenJpaEntity entity = new BlacklistedTokenJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setTokenJti(tokenJti);
        entity.setExpiresAt(expiresAt);
        entity.setCreatedAt(LocalDateTime.now());
        jpaRepository.save(entity);
    }

    @Override
    public boolean isBlacklisted(String tokenJti) {
        return jpaRepository.existsByTokenJti(tokenJti);
    }
}
