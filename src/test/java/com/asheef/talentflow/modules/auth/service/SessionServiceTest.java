package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.constants.RedisConstants;
import com.asheef.talentflow.modules.auth.dto.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.dto.SessionDto;
import com.asheef.talentflow.modules.auth.excpetion.InvalidRefreshTokenException;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SessionServiceTest {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

//    @AfterEach
//    void cleanup() {
//        redisTemplate.delete();
//        redisTemplate.delete("talentflow:counter");
//        redisTemplate.delete("talentflow:user:101:role");
//        redisTemplate.delete("talentflow:employee:101");
//        redisTemplate.delete("talentflow:notifications");
//    }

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

    @Test
    void rotateRefreshTokenTest() throws NoSuchAlgorithmException {

        Long userId = 101L;

        CreatedSessionDto mobileSession = sessionService.createSession(userId, "Mobile");
        CreatedSessionDto laptopSession = sessionService.createSession(userId, "Laptop");

        SessionDto sessionDto = sessionService.validateRefreshToken(mobileSession.refreshToken());

        String oldHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(mobileSession.refreshToken().getBytes(StandardCharsets.UTF_8))
        );

        String oldRefreshKey = RedisConstants.REFRESH_PREFIX + oldHash;

        CreatedSessionDto rotatedSession = sessionService.rotateRefreshToken(sessionDto);

        assertNotNull(rotatedSession);
        assertNotNull(rotatedSession.sessionId());
        assertNotNull(rotatedSession.refreshToken());
        assertEquals(43, rotatedSession.refreshToken().length());

        assertEquals(mobileSession.sessionId(), rotatedSession.sessionId());

        assertThrows(InvalidRefreshTokenException.class,
                () -> sessionService.validateRefreshToken(mobileSession.refreshToken())
        );

        SessionDto newSessionDto = sessionService.validateRefreshToken(rotatedSession.refreshToken());

        assertEquals(userId, newSessionDto.userId());
        assertEquals(mobileSession.sessionId(), newSessionDto.sessionId());
        assertEquals("Mobile", newSessionDto.deviceInfo());

        String newHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(rotatedSession.refreshToken().getBytes(StandardCharsets.UTF_8))
        );

        String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + mobileSession.sessionId();

        assertEquals(newHash,
                redisTemplate.opsForHash().get(sessionKey, "refreshTokenHash")
        );

        assertFalse(redisTemplate.hasKey(oldRefreshKey));

        String newRefreshKey = RedisConstants.REFRESH_PREFIX + newHash;

        assertTrue(redisTemplate.hasKey(newRefreshKey));

        assertEquals(userId + ":" + mobileSession.sessionId(),
                redisTemplate.opsForValue().get(newRefreshKey)
        );

        SessionDto laptopSessionDto = sessionService.validateRefreshToken(laptopSession.refreshToken());

        assertEquals(userId, laptopSessionDto.userId());
        assertEquals(laptopSession.sessionId(), laptopSessionDto.sessionId());
        assertEquals("Laptop", laptopSessionDto.deviceInfo());

        String laptopSessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + laptopSession.sessionId();

        assertTrue(redisTemplate.hasKey(sessionKey));
        assertTrue(redisTemplate.hasKey(laptopSessionKey));

        redisTemplate.delete(sessionKey);
        redisTemplate.delete(laptopSessionKey);

        redisTemplate.delete(RedisConstants.USER_SESSION_PREFIX + userId);

        redisTemplate.delete(oldRefreshKey);
        redisTemplate.delete(newRefreshKey);

        String laptopHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(laptopSession.refreshToken().getBytes(StandardCharsets.UTF_8))
        );

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + laptopHash);
    }

    @Test
    void logoutTest() throws NoSuchAlgorithmException {
        Long userId = 101L;

        CreatedSessionDto mobileSession = sessionService.createSession(userId, "Mobile");
        CreatedSessionDto laptopSession = sessionService.createSession(userId, "Laptop");

        SessionDto mobileLogin = sessionService.validateRefreshToken(mobileSession.refreshToken());
        assertNotNull(mobileLogin);

        String mobileSessionKeyBeforeLogout = RedisConstants.SESSION_PREFIX + userId + ":" + mobileSession.sessionId();
        assertTrue(redisTemplate.hasKey(mobileSessionKeyBeforeLogout));

        sessionService.logout(userId, mobileSession.sessionId());

        String mobileSessionKeyAfterLogout = RedisConstants.SESSION_PREFIX + userId + ":" + mobileSession.sessionId();
        assertFalse(redisTemplate.hasKey(mobileSessionKeyAfterLogout));

        assertFalse(redisTemplate.opsForSet().isMember(RedisConstants.USER_SESSION_PREFIX + userId,
                mobileSession.sessionId()));

        assertThrows(InvalidRefreshTokenException.class, () -> sessionService.validateRefreshToken(mobileSession.refreshToken()));

        assertNotNull(sessionService.validateRefreshToken(laptopSession.refreshToken()));
    }

    @Test
    void logoutAllTest() throws NoSuchAlgorithmException {

        Long userId = 101L;
        Long anotherUserId = 102L;

        CreatedSessionDto mobileSession = sessionService.createSession(userId, "Mobile");
        CreatedSessionDto laptopSession = sessionService.createSession(userId, "Laptop");
        CreatedSessionDto tabletSession = sessionService.createSession(userId, "Tablet");

        CreatedSessionDto anotherUserSession = sessionService.createSession(anotherUserId, "Mobile");
        String mobileHash = hashToken(mobileSession.refreshToken());
        String laptopHash = hashToken(laptopSession.refreshToken());
        String tabletHash = hashToken(tabletSession.refreshToken());

        sessionService.logoutAll(userId);

        assertThrows(InvalidRefreshTokenException.class,
                () -> sessionService.validateRefreshToken(mobileSession.refreshToken())
        );

        assertThrows(InvalidRefreshTokenException.class,
                () -> sessionService.validateRefreshToken(laptopSession.refreshToken())
        );

        assertThrows(InvalidRefreshTokenException.class,
                () -> sessionService.validateRefreshToken(tabletSession.refreshToken())
        );

        String mobileSessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + mobileSession.sessionId();
        String laptopSessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + laptopSession.sessionId();
        String tabletSessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + tabletSession.sessionId();

        assertFalse(redisTemplate.hasKey(mobileSessionKey));
        assertFalse(redisTemplate.hasKey(laptopSessionKey));
        assertFalse(redisTemplate.hasKey(tabletSessionKey));

        assertFalse(redisTemplate.hasKey(RedisConstants.REFRESH_PREFIX + mobileHash));
        assertFalse(redisTemplate.hasKey(RedisConstants.REFRESH_PREFIX + laptopHash));
        assertFalse(redisTemplate.hasKey(RedisConstants.REFRESH_PREFIX + tabletHash));

        String userSessionsKey = RedisConstants.USER_SESSION_PREFIX + userId;

        assertFalse(redisTemplate.hasKey(userSessionsKey));

        SessionDto anotherUserSessionDto = sessionService.validateRefreshToken(anotherUserSession.refreshToken());
        assertEquals(anotherUserId, anotherUserSessionDto.userId());
        assertEquals(anotherUserSession.sessionId(), anotherUserSessionDto.sessionId());

        String anotherUserSessionKey = RedisConstants.SESSION_PREFIX + anotherUserId + ":" + anotherUserSession.sessionId();

        String anotherUserSessionsKey = RedisConstants.USER_SESSION_PREFIX + anotherUserId;

        redisTemplate.delete(anotherUserSessionKey);
        redisTemplate.delete(anotherUserSessionsKey);
        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + hashToken(anotherUserSession.refreshToken()));
    }

    private String hashToken(String token) throws NoSuchAlgorithmException {

        return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(token.getBytes(StandardCharsets.UTF_8))
        );
    }

    @Test
    void getAllActiveSessionsTest() throws NoSuchAlgorithmException {

        Long userId = 101L;
        String userSessionsKey = RedisConstants.USER_SESSION_PREFIX + userId;

        redisTemplate.delete(userSessionsKey);

        CreatedSessionDto mobileSession = sessionService.createSession(userId, "Mobile");
        CreatedSessionDto laptopSession = sessionService.createSession(userId, "Laptop");
        CreatedSessionDto tabSession = sessionService.createSession(userId, "Tab");

        List<SessionDto> allActiveSessions = sessionService.getAllActiveSessions(userId);

        assertEquals(3, allActiveSessions.size());

        Set<String> devices = allActiveSessions.stream()
                .map(SessionDto::deviceInfo)
                .collect(Collectors.toSet());

        assertEquals(Set.of("Mobile", "Laptop", "Tab"), devices);

        for (SessionDto session : allActiveSessions) {
            assertEquals(userId, session.userId());
            assertNotNull(session.sessionId());
            assertNotNull(session.createdAt());
            assertNotNull(session.lastUsedAt());
            assertNotNull(session.deviceInfo());
        }

        Set<Object> members = redisTemplate.opsForSet().members(userSessionsKey);

        assertNotNull(members);
        assertEquals(3, members.size());

        for (Object sessionId : members) {
            String sessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + sessionId;
            assertTrue(redisTemplate.hasKey(sessionKey));

            Map<Object, Object> entries = redisTemplate.opsForHash().entries(sessionKey);

            if (entries.isEmpty()) {
                continue;
            }

            assertEquals(userId.toString(), entries.get("userId"));

            Object refreshTokenHash = entries.get("refreshTokenHash");
            Object deviceInfo = entries.get("deviceInfo");

            if (deviceInfo.equals("Mobile")) {
                assertEquals(hashToken(mobileSession.refreshToken()), refreshTokenHash);
            } else if (deviceInfo.equals("Laptop")) {
                assertEquals(hashToken(laptopSession.refreshToken()), refreshTokenHash);
            } else if (deviceInfo.equals("Tab")) {
                assertEquals(hashToken(tabSession.refreshToken()), refreshTokenHash);
            }
        }

        String deletedSessionKey = RedisConstants.SESSION_PREFIX + userId + ":" + mobileSession.sessionId();

        redisTemplate.delete(deletedSessionKey);

        List<SessionDto> remainingSessions = sessionService.getAllActiveSessions(userId);

        assertEquals(2, remainingSessions.size());

        assertTrue(remainingSessions.stream().noneMatch(session -> session.sessionId().equals(mobileSession.sessionId())));

        redisTemplate.delete(userSessionsKey);

        List<SessionDto> emptySessions = sessionService.getAllActiveSessions(userId);

        assertNotNull(emptySessions);
        assertTrue(emptySessions.isEmpty());

        String laptopKey = RedisConstants.SESSION_PREFIX + userId + ":" + laptopSession.sessionId();

        String tabKey = RedisConstants.SESSION_PREFIX + userId + ":" + tabSession.sessionId();

        redisTemplate.delete(laptopKey);
        redisTemplate.delete(tabKey);

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + hashToken(mobileSession.refreshToken()));

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + hashToken(laptopSession.refreshToken()));

        redisTemplate.delete(RedisConstants.REFRESH_PREFIX + hashToken(tabSession.refreshToken()));

        redisTemplate.delete(userSessionsKey);
    }
}