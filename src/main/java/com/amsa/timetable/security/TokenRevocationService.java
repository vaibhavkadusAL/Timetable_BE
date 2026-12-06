package com.amsa.timetable.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TokenRevocationService {

    private static final int MAX_ENTRIES = 10_000;

    private final Map<String, Long> revokedJtis = new ConcurrentHashMap<>();
    private final Map<Long, AtomicLong> userVersions = new ConcurrentHashMap<>();

    public void revokeToken(String jti, long expiresAtEpochMs) {
        if (jti == null || jti.isBlank()) {
            return;
        }
        cleanupExpired();
        revokedJtis.put(jti, expiresAtEpochMs);
    }

    public void revokeAllForUser(Long userId) {
        if (userId != null) {
            userVersions.computeIfAbsent(userId, k -> new AtomicLong(0)).incrementAndGet();
        }
    }

    public long getCurrentUserVersion(Long userId) {
        if (userId == null) {
            return 0L;
        }
        return userVersions.computeIfAbsent(userId, k -> new AtomicLong(0)).get();
    }

    public boolean isTokenRevoked(String jti, Long userId, long tokenVersion) {
        cleanupExpired();
        if (jti != null && revokedJtis.containsKey(jti)) {
            return true;
        }
        if (userId != null) {
            long minVersion = getCurrentUserVersion(userId);
            if (tokenVersion < minVersion) {
                return true;
            }
        }
        return false;
    }

    private void cleanupExpired() {
        long now = Instant.now().toEpochMilli();
        revokedJtis.entrySet().removeIf(entry -> entry.getValue() < now);
        if (revokedJtis.size() > MAX_ENTRIES) {
            revokedJtis.clear();
        }
    }
}
