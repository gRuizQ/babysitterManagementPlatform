package com.babysitter.platform.repository;

import com.babysitter.platform.model.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String> {
    Optional<RefreshToken> findByTokenAndRevokedFalse(String token);
    void deleteByExpiresAtBefore(Instant instant);
}
