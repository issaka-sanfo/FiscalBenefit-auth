package com.fiscalbenefit.auth.domain.port;

import java.time.LocalDateTime;

public interface TokenBlacklistRepository {
    void blacklist(String tokenJti, LocalDateTime expiresAt);
    boolean isBlacklisted(String tokenJti);
}
