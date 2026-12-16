package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.constants.Constant;
import com.asheef.talentflow.common.constants.RedisConstants;
import com.asheef.talentflow.modules.auth.dto.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.dto.SessionDto;
import com.asheef.talentflow.modules.auth.excpetion.InvalidRefreshTokenException;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static java.awt.Color.red;

@Service
public class SessionService {

    private final RedisTemplate<String, Object> redisTemplate;

    public SessionService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public CreatedSessionDto createSession(Long userId, String deviceInfo) throws NoSuchAlgorithmException {
        LocalDateTime now = LocalDateTime.now();

        String sessionId = UUID.randomUUID().toString();

        String refreshToken = generateRefreshToken();
        String hashedRefreshToken = hashRefreshToken(refreshToken);

        String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + sessionId;
        String userSessionKey = RedisConstants.USER_SESSION_PREFIX + userId;
        String hashedTokenKey = RedisConstants.REFRESH_PREFIX + hashedRefreshToken;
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
        redisTemplate.expire(sessionKey, Duration.ofDays(7));
        redisTemplate.opsForValue().set(hashedTokenKey, userId + ":" + sessionId, Duration.ofDays(7));

        return new CreatedSessionDto(sessionId, refreshToken);
    }

    public SessionDto validateRefreshToken(String refreshToken) throws NoSuchAlgorithmException {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException(Constant.REFRESH_TOKEN);
        }

        String hashedToken = hashRefreshToken(refreshToken);
        String hashedTokenKey = RedisConstants.REFRESH_PREFIX + hashedToken;
        String sessionReference = (String) redisTemplate.opsForValue().get(hashedTokenKey);

        if (sessionReference == null) {
            throw new InvalidRefreshTokenException(Constant.REFRESH_TOKEN);
        }

        String sessionKey = RedisConstants.SESSION_PREFIX + sessionReference;

        Map<Object, Object> sessionData = redisTemplate.opsForHash().entries(sessionKey);

        if (sessionData.isEmpty()) {
            throw new InvalidRefreshTokenException("Session is invalid or expired");
        }

        Long userId = Long.parseLong(sessionData.get("userId").toString());
        String sessionId = sessionData.get("sessionId").toString();

        Object storedHash = sessionData.get("refreshTokenHash");

        if (storedHash == null || !hashedToken.equals(storedHash.toString())) {
            throw new InvalidRefreshTokenException("Refresh token is invalid");
        }

        return new SessionDto(sessionId, userId, storedHash.toString(), (String) sessionData.get("deviceInfo"),
                LocalDateTime.parse((String) sessionData.get("createdAt")), LocalDateTime.parse((String) sessionData.get("lastUsedAt")));
    }

    public CreatedSessionDto rotateRefreshToken(SessionDto sessionDto) throws NoSuchAlgorithmException {

        String sessionKey = RedisConstants.SESSION_PREFIX + sessionDto.userId() + ":" + sessionDto.sessionId();

        String newToken = generateRefreshToken();
        String newHashToken = hashRefreshToken(newToken);

        redisTemplate.opsForHash().put(sessionKey, "refreshTokenHash", newHashToken);
        redisTemplate.opsForHash().put(sessionKey, "lastUsedAt", LocalDateTime.now().toString());

        redisTemplate.expire(sessionKey, Duration.ofDays(7));
        redisTemplate.opsForValue().set(RedisConstants.REFRESH_PREFIX + newHashToken, sessionDto.userId() + ":" +
                sessionDto.sessionId(), Duration.ofDays(7));

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + sessionDto.refreshTokenHash());

        return new CreatedSessionDto(sessionDto.sessionId(), newToken);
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

    public String[] getSessionAndUserIdUsingRefreshToken(String refreshToken) {

        String refreshKey = RedisConstants.REFRESH_PREFIX + refreshToken;
        if (!redisTemplate.hasKey(refreshKey))
            throw new RuntimeException("Invalid Refresh Token");
        String userIdAndSession = redisTemplate.opsForValue().get(refreshToken).toString();

        return userIdAndSession.split(":");

    }

    public void logout(Long userId, String sessionId) {

        String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + sessionId;

        Object refreshTokenHash = redisTemplate.opsForHash().get(sessionKey, "refreshTokenHash");

        if (refreshTokenHash == null) {
            return;
        }

        redisTemplate.delete(sessionKey);

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + refreshTokenHash);

        redisTemplate.opsForSet().remove(RedisConstants.USER_SESSION_PREFIX + userId, sessionId);
    }

    public void logoutAll(Long userId) {
        String userSessions = RedisConstants.USER_SESSION_PREFIX + userId;

        Set<Object> members = redisTemplate.opsForSet().members(userSessions);

        if (members == null || members.isEmpty()) {
            return;
        }

        for (Object sessionId : members) {
            String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + sessionId;

            Object refreshTokenHash = redisTemplate.opsForHash().get(sessionKey, "refreshTokenHash");
            if (refreshTokenHash != null)
                redisTemplate.delete(RedisConstants.REFRESH_PREFIX + refreshTokenHash);

            redisTemplate.delete(sessionKey);
        }

        redisTemplate.delete(userSessions);
    }


    public List<SessionDto> getAllActiveSessions(Long userId) {

        List<SessionDto> res = new ArrayList<>();
        String userSessionsKey = RedisConstants.USER_SESSION_PREFIX + userId;

        Set<Object> members = redisTemplate.opsForSet().members(userSessionsKey);

        for (Object sessionId : members) {
            String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + sessionId;
            HashOperations<String, Object, Object> ops = redisTemplate.opsForHash();
            Map<Object, Object> entries = ops.entries(sessionKey);

            if (entries.isEmpty()) {
                continue;
            }

            res.add(new SessionDto(
                    sessionId.toString(),
                    userId,
                    entries.get("refreshTokenHash").toString(),
                    entries.get("deviceInfo").toString(),
                    LocalDateTime.parse(entries.get("createdAt").toString()),
                    LocalDateTime.parse(entries.get("lastUsedAt").toString())
            ));

        }
        return res;
    }
}
