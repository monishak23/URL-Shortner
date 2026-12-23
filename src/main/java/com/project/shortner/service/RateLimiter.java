package com.project.shortner.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class RateLimiter {

    public record Result(boolean allowed, long retryAfterSeconds) {}

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List> script = new DefaultRedisScript<>();

    public RateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
        script.setLocation(new ClassPathResource("scripts/sliding_window.lua"));
        script.setResultType(List.class);
    }

    @SuppressWarnings("unchecked")
    public Result check(String clientId, int limit, Duration window) {
        try {
            List<Long> r = (List<Long>) redis.execute(
                    script,
                    List.of("rate:create:" + clientId),
                    String.valueOf(window.toMillis()),
                    String.valueOf(limit),
                    UUID.randomUUID().toString());

            if (r == null || r.get(0) == 1L) {
                return new Result(true, 0);
            }
            long seconds = Math.max(1, (long) Math.ceil(r.get(1) / 1000.0));
            return new Result(false, seconds);
        } catch (DataAccessException e) {
            return new Result(true, 0); // Redis down: fail open
        }
    }
}