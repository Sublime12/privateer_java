package com.privateer.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Service
public class RedisSessionService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${privateer.session.ttl-seconds:86400}")
    private long sessionTtlSeconds;

    public RedisSessionService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    private String getKey(String sid) {
        return "sess:" + sid;
    }

    public String generateSid() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public UserSession getSession(String sid) {
        if (sid == null || sid.isBlank()) return null;
        try {
            String raw = redisTemplate.opsForValue().get(getKey(sid));
            if (raw != null) {
                redisTemplate.expire(getKey(sid), sessionTtlSeconds, TimeUnit.SECONDS);
                return objectMapper.readValue(raw, UserSession.class);
            }
        } catch (Exception e) {
            // Log & ignore invalid session
        }
        return null;
    }

    public void saveSession(String sid, UserSession session) {
        if (sid == null || sid.isBlank() || session == null) return;
        try {
            String raw = objectMapper.writeValueAsString(session);
            redisTemplate.opsForValue().set(getKey(sid), raw, sessionTtlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save session to Redis", e);
        }
    }

    public void deleteSession(String sid) {
        if (sid != null && !sid.isBlank()) {
            redisTemplate.delete(getKey(sid));
        }
    }

    public long getSessionTtlSeconds() {
        return sessionTtlSeconds;
    }
}
