package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.dto.SessionDto;
import com.asheef.talentflow.modules.auth.excpetion.InvalidRefreshTokenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SessionServiceTest {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    void createSessionTest() throws NoSuchAlgorithmException {

        Long userId = 101L;
        String deviceInfo = "Mobile";

        CreatedSessionDto session = sessionService.createSession(userId, deviceInfo);
        assertNotNull(session);
        assertNotNull(session.sessionId());
        assertNotNull(session.refreshToken());
        assertEquals(43, session.refreshToken().length());

        String sessionKey = "talentflow:session:" + userId + ":" + session.sessionId();
        Boolean hasKey = redisTemplate.hasKey(sessionKey);
        assertTrue(hasKey);

        String userSessionKey = "talentflow:user:sessions:" + userId;
        assertTrue(redisTemplate.hasKey(userSessionKey));
        assertTrue(redisTemplate.opsForSet().isMember(userSessionKey, session.sessionId()));

        HashOperations<String, Object, Object> ops = redisTemplate.opsForHash();

        Object sessionUserId = ops.get(sessionKey, "userId");
        assertEquals("101", sessionUserId);

        Object sessionId = ops.get(sessionKey, "sessionId");
        assertEquals(session.sessionId(), sessionId);

        Object hasRefresh = ops.get(sessionKey, "refreshTokenHash");
        assertNotNull(hasRefresh);
        assertEquals(64, hasRefresh.toString().length());
        assertNotEquals(session.refreshToken(), hasRefresh);


        String hashedTokenKey = "talentflow:refresh:" + hasRefresh;
        assertTrue(redisTemplate.hasKey(hashedTokenKey));
        Object hashedTokenInRedis = redisTemplate.opsForValue().get(hashedTokenKey);
        assertNotNull(hashedTokenInRedis);
        assertEquals(userId + ":" + sessionId, hashedTokenInRedis);

        Long expire1 = redisTemplate.getExpire(hashedTokenKey, TimeUnit.DAYS);
        assertTrue(expire1 > 0);
        assertTrue(expire1 <= 7);

        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(
                        session.refreshToken().getBytes(StandardCharsets.UTF_8)
                ));
        assertEquals(expectedHash, hasRefresh);

        Object deviceInfoRedis = ops.get(sessionKey, "deviceInfo");
        assertEquals(deviceInfo, deviceInfoRedis);

        Long expire = redisTemplate.getExpire(sessionKey, TimeUnit.DAYS);

        assertTrue(expire > 0);
        assertTrue(expire <= 7);
        redisTemplate.delete(sessionKey);
        redisTemplate.delete(userSessionKey);
        redisTemplate.delete(hashedTokenKey);
    }

    @Test
    void validateRefreshTokenTest() throws NoSuchAlgorithmException {
        Long userId = 101L;
        String deviceInfo = "Mobile";

        CreatedSessionDto session = sessionService.createSession(userId, deviceInfo);

        String token = session.refreshToken();

        assertThrows(InvalidRefreshTokenException.class, () -> sessionService.validateRefreshToken(null));
        assertThrows(InvalidRefreshTokenException.class, () -> sessionService.validateRefreshToken(""));
        assertThrows(InvalidRefreshTokenException.class, () -> sessionService.validateRefreshToken("token"));

        SessionDto sessionDto = sessionService.validateRefreshToken(token);
        assertEquals(userId, sessionDto.userId());
        assertEquals(deviceInfo, sessionDto.deviceInfo());
        assertEquals(session.sessionId(), sessionDto.sessionId());

        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(token.getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(expectedHash, sessionDto.refreshTokenHash());
        assertNotNull(sessionDto.createdAt());
        assertNotNull(sessionDto.lastUsedAt());

        String sessionKey = "talentflow:session:" + userId + ":" + session.sessionId();
        String userSessionKey = "talentflow:user:sessions:" + userId;
        String hashedTokenKey = "talentflow:refresh:" + expectedHash;

        redisTemplate.delete(sessionKey);
        redisTemplate.delete(userSessionKey);
        redisTemplate.delete(hashedTokenKey);
    }
}