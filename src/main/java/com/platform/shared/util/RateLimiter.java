package com.platform.shared.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Simple Redis-based rate limiter using sliding window counter.
 * Can be used to protect any endpoint from abuse.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final StringRedisTemplate redisTemplate;

    /**
     * Check if a request is allowed under the rate limit.
     *
     * @param key         unique identifier (e.g., ip:endpoint, or
     *                    tenantId:endpoint)
     * @param maxRequests maximum requests allowed in the window
     * @param window      time window duration
     * @return true if the request is allowed, false if rate limited
     */
    public boolean isAllowed(String key, int maxRequests, Duration window) {
        String redisKey = "rate_limit:" + key;

        Long currentCount = redisTemplate.opsForValue().increment(redisKey);
        if (currentCount == null) {
            return false;
        }

        if (currentCount == 1) {
            redisTemplate.expire(redisKey, window);
        }

        boolean allowed = currentCount <= maxRequests;
        if (!allowed) {
            log.warn("Rate limit exceeded for key: {} (count: {}, max: {})", key, currentCount, maxRequests);
        }
        return allowed;
    }

    /**
     * Get remaining requests for a key.
     */
    public long getRemainingRequests(String key, int maxRequests) {
        String redisKey = "rate_limit:" + key;
        String value = redisTemplate.opsForValue().get(redisKey);
        if (value == null) {
            return maxRequests;
        }
        return Math.max(0, maxRequests - Long.parseLong(value));
    }
}
