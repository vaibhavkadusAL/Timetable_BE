package com.amsa.timetable.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private static final long WINDOW_MS = 60_000L;
    private static final int AUTH_LIMIT_PER_MIN = 20;
    private static final int CHATBOT_LIMIT_PER_MIN = 35;
    private static final int API_LIMIT_PER_MIN = 150;
    private static final int MAX_BUCKETS = 15_000;

    private static final class WindowCounter {
        long windowStartMs;
        int count;
    }

    private final Map<String, WindowCounter> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        if (path == null || !path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String tier;
        int limit;
        if (path.startsWith("/api/auth/login") || path.equals("/api/auth/refresh")) {
            tier = "AUTH";
            limit = AUTH_LIMIT_PER_MIN;
        } else if (path.startsWith("/api/chatbot/query") || path.equals("/api/chatbot/feedback")) {
            tier = "CHATBOT";
            limit = CHATBOT_LIMIT_PER_MIN;
        } else {
            tier = "API";
            limit = API_LIMIT_PER_MIN;
        }

        String clientIp = extractClientIp(request);
        String bucketKey = tier + ":" + clientIp;
        long now = System.currentTimeMillis();

        if (buckets.size() > MAX_BUCKETS) {
            buckets.entrySet().removeIf(e -> now - e.getValue().windowStartMs >= WINDOW_MS);
        }

        WindowCounter counter = buckets.compute(bucketKey, (k, existing) -> {
            WindowCounter c = existing != null ? existing : new WindowCounter();
            if (now - c.windowStartMs >= WINDOW_MS) {
                c.windowStartMs = now;
                c.count = 1;
            } else {
                c.count++;
            }
            return c;
        });

        if (counter.count > limit) {
            log.warn("Rate limit exceeded [tier={}, count={}]", tier, counter.count);
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":429,\"error\":\"TOO_MANY_REQUESTS\",\"message\":\"Too many requests. Please wait and try again.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    public static String extractClientIp(HttpServletRequest request) {
        return request.getRemoteAddr() != null && !request.getRemoteAddr().isBlank()
                ? request.getRemoteAddr()
                : "unknown";
    }
}
