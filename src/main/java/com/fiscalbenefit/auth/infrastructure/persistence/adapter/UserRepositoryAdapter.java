package com.fiscalbenefit.auth.infrastructure.persistence.adapter;

import com.fiscalbenefit.auth.domain.model.Role;
import com.fiscalbenefit.auth.domain.model.User;
import com.fiscalbenefit.auth.domain.port.UserRepository;
import com.fiscalbenefit.auth.infrastructure.persistence.entity.RoleJpaEntity;
import com.fiscalbenefit.auth.infrastructure.persistence.entity.UserJpaEntity;
import com.fiscalbenefit.auth.infrastructure.persistence.repository.RoleJpaRepository;
import com.fiscalbenefit.auth.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final RoleJpaRepository roleJpaRepository;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository, RoleJpaRepository roleJpaRepository) {
        this.userJpaRepository = userJpaRepository;
        this.roleJpaRepository = roleJpaRepository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = toJpaEntity(user);
        UserJpaEntity saved = userJpaRepository.save(entity);
        return toDomainEntity(saved);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email).map(this::toDomainEntity);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaRepository.findById(id).map(this::toDomainEntity);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    private UserJpaEntity toJpaEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.getId());
        entity.setEmail(user.getEmail());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setFirstName(user.getFirstName());
        entity.setLastName(user.getLastName());
        entity.setEnabled(user.isEnabled());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setUpdatedAt(user.getUpdatedAt());

        Set<RoleJpaEntity> roleEntities = user.getRoles().stream()
                .map(role -> roleJpaRepository.findByName(role.name())
                        .orElseThrow(() -> new IllegalStateException("Role not found: " + role.name())))
                .collect(Collectors.toSet());
        entity.setRoles(roleEntities);

        return entity;
    }

    private User toDomainEntity(UserJpaEntity entity) {
        Set<Role> roles = entity.getRoles().stream()
                .map(r -> Role.valueOf(r.getName()))
                .collect(Collectors.toSet());

        return User.reconstitute(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.isEnabled(),
                roles,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
