package com.fiscalbenefit.auth.infrastructure.persistence.adapter;

import com.fiscalbenefit.auth.domain.model.RefreshToken;
import com.fiscalbenefit.auth.domain.port.RefreshTokenRepository;
import com.fiscalbenefit.auth.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import com.fiscalbenefit.auth.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenJpaEntity entity = toJpaEntity(refreshToken);
        RefreshTokenJpaEntity saved = jpaRepository.save(entity);
        return toDomainEntity(saved);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpaRepository.findByToken(token).map(this::toDomainEntity);
    }

    @Override
    @Transactional
    public void revokeAllByUserId(UUID userId) {
        jpaRepository.revokeAllByUserId(userId);
    }

    private RefreshTokenJpaEntity toJpaEntity(RefreshToken rt) {
        RefreshTokenJpaEntity entity = new RefreshTokenJpaEntity();
        entity.setId(rt.getId());
        entity.setToken(rt.getToken());
        entity.setUserId(rt.getUserId());
        entity.setExpiresAt(rt.getExpiresAt());
        entity.setRevoked(rt.isRevoked());
        entity.setCreatedAt(rt.getCreatedAt());
        return entity;
    }

    private RefreshToken toDomainEntity(RefreshTokenJpaEntity entity) {
        return RefreshToken.reconstitute(
                entity.getId(),
                entity.getToken(),
                entity.getUserId(),
                entity.getExpiresAt(),
                entity.isRevoked(),
                entity.getCreatedAt()
        );
    }
}
