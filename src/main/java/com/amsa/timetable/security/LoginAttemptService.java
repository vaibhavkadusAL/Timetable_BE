package com.amsa.timetable.security;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int MAX_IP_FAILURES = 15;
    private static final long LOCK_DURATION_MS = 5 * 60 * 1000L; // 5-minute temporary lockout (anti-DoS)
    private static final int MAX_TRACKED_KEYS = 10_000;

    private static final class AttemptRecord {
        int failedAttempts;
        long lockUntilMs;
        long lastAttemptMs;
    }

    private final Map<String, AttemptRecord> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String username, String clientIp) {
        long now = System.currentTimeMillis();
        return isKeyBlocked(comboKey(username, clientIp), now) || isKeyBlocked(ipKey(clientIp), now);
    }

    public int recordFailure(String username, String clientIp) {
        long now = System.currentTimeMillis();
        cleanup(now);
        int comboFailures = incrementKey(comboKey(username, clientIp), MAX_FAILED_ATTEMPTS, now);
        incrementKey(ipKey(clientIp), MAX_IP_FAILURES, now);
        return comboFailures;
    }

    public void recordSuccess(String username, String clientIp) {
        attempts.remove(comboKey(username, clientIp));
    }

    private boolean isKeyBlocked(String key, long now) {
        AttemptRecord rec = attempts.get(key);
        if (rec == null) return false;
        if (rec.lockUntilMs > now) {
            return true;
        }
        if (rec.lockUntilMs > 0 && rec.lockUntilMs <= now) {
            attempts.remove(key);
        }
        return false;
    }

    private int incrementKey(String key, int maxThreshold, long now) {
        AttemptRecord rec = attempts.compute(key, (k, existing) -> {
            AttemptRecord r = existing != null ? existing : new AttemptRecord();
            if (now - r.lastAttemptMs > LOCK_DURATION_MS) {
                r.failedAttempts = 0;
                r.lockUntilMs = 0;
            }
            r.failedAttempts++;
            r.lastAttemptMs = now;
            if (r.failedAttempts >= maxThreshold) {
                r.lockUntilMs = now + LOCK_DURATION_MS;
            }
            return r;
        });
        return rec.failedAttempts;
    }

    private void cleanup(long now) {
        if (attempts.size() > MAX_TRACKED_KEYS) {
            attempts.entrySet().removeIf(e -> now - e.getValue().lastAttemptMs > LOCK_DURATION_MS);
        }
    }

    private static String ipKey(String ip) {
        return "ip:" + (ip != null ? ip : "unknown");
    }

    private static String comboKey(String username, String ip) {
        return "ui:" + (username != null ? username.trim().toLowerCase() : "unknown") + ":" + (ip != null ? ip : "unknown");
    }
}
