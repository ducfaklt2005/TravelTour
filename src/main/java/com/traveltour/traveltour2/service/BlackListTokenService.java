package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.security.JwtTokenProvider;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
public class BlackListTokenService {
    private static final String KEY_PREFIX = "blacklist:token:";
    // co the autowire cung duoc vi no cung chi la 1 kieu inject
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtTokenProvider jwtTokenProvider;

    public BlackListTokenService(RedisTemplate<String, String> redisTemplate, JwtTokenProvider jwtTokenProvider) {
        this.redisTemplate = redisTemplate;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public boolean blackListToken(String token, Duration ttl) {
        if (!StringUtils.hasText(token) || ttl == null || ttl.isZero() || ttl.isNegative()) return false;
        String key = KEY_PREFIX + token;
        redisTemplate.opsForValue().set(key, "blacklistToken", ttl.getSeconds(), TimeUnit.SECONDS);
        return true;
    }

    public boolean isBlackListToken(String token) {
        if (!StringUtils.hasText(token)) return false;
        return redisTemplate.hasKey(KEY_PREFIX + token);
    }
}
