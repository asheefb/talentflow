package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.dto.SessionDto;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SessionService {

    private final RedisTemplate<String, Object> redisTemplate;

    public SessionService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public CreatedSessionDto createSession(Long userId, String deviceInfo) throws NoSuchAlgorithmException {
        String sessionId = UUID.randomUUID().toString();

        String refreshToken = generateRefreshToken();

        String hashedRefreshToken = hashRefreshToken(refreshToken);

        String sessionKey = "talentflow:session:" + userId + ":" + sessionId;

        String userSessionKey = "talentflow:user:sessions:" + userId;

        LocalDateTime now = LocalDateTime.now();

//        SessionDto session = new SessionDto(sessionId, userId, hashedRefreshToken, deviceInfo, now, null);

        Map<String, String> map = new HashMap<>();
        map.put("sessionId", sessionId);
        map.put("userId", String.valueOf(userId));
        map.put("refreshTokenHash", hashedRefreshToken);
        map.put("deviceInfo", deviceInfo);
        map.put("createdAt", String.valueOf(now));
        map.put("lastUsedAt", String.valueOf(now));

        HashOperations<String, Object, Object> ops = redisTemplate.opsForHash();
        ops.putAll(sessionKey, map);

        redisTemplate.opsForSet().add(userSessionKey, sessionId);

        return new CreatedSessionDto(sessionId, refreshToken);
    }

    private String generateRefreshToken() {
        SecureRandom secureRandom = new SecureRandom();

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashRefreshToken(String refreshToken) throws NoSuchAlgorithmException {

        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

        byte[] bytes = refreshToken.getBytes(StandardCharsets.UTF_8);

        byte[] digest = messageDigest.digest(bytes);

        return HexFormat.of().formatHex(digest);
    }
}
