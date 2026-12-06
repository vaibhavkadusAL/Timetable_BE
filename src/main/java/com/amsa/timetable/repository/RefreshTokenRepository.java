package com.amsa.timetable.repository;

import com.amsa.timetable.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findByTokenFamily(String tokenFamily);
    List<RefreshToken> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    void deleteByExpiresAtBefore(Instant cutoff);
}
