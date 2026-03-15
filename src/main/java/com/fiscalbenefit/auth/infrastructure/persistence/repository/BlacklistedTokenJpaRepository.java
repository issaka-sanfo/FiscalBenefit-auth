package com.fiscalbenefit.auth.infrastructure.persistence.repository;

import com.fiscalbenefit.auth.infrastructure.persistence.entity.BlacklistedTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BlacklistedTokenJpaRepository extends JpaRepository<BlacklistedTokenJpaEntity, UUID> {
    boolean existsByTokenJti(String tokenJti);
}
