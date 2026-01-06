package com.dashboardmonitoring.config.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "used_refresh_token:";
    private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;
    private static final String USED_VALUE = "used";
    private static final String PROCESSING_VALUE = "processing";

    public boolean isRefreshTokenUsed(String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + refreshToken;
        String value = redisTemplate.opsForValue().get(key);
        boolean isUsed = USED_VALUE.equals(value) || PROCESSING_VALUE.equals(value);
        return isUsed;
    }

    public boolean markRefreshTokenAsProcessing(String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + refreshToken;

        // Use SET with NX (only set if not exists) to atomically check and mark
        Boolean success = redisTemplate.opsForValue().setIfAbsent(
                key,
                PROCESSING_VALUE,
                REFRESH_TOKEN_EXPIRY_DAYS,
                TimeUnit.DAYS
        );

        boolean acquiredLock = Boolean.TRUE.equals(success);
        return acquiredLock;
    }

    public void confirmRefreshTokenUsage(String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + refreshToken;

        redisTemplate.opsForValue().set(
                key,
                USED_VALUE,
                REFRESH_TOKEN_EXPIRY_DAYS,
                TimeUnit.DAYS
        );

    }

    public void releaseProcessingLock(String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + refreshToken;
        String currentValue = redisTemplate.opsForValue().get(key);

        if (PROCESSING_VALUE.equals(currentValue)) {
            redisTemplate.delete(key);
        }
    }

//    public void invalidateRefreshToken(String refreshToken) {
//        String key = REFRESH_TOKEN_PREFIX + refreshToken;
//        redisTemplate.delete(key);
//    }
}