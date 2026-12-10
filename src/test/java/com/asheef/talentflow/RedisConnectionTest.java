package com.asheef.talentflow;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RedisConnectionTest {

    @AfterEach
    void cleanup() {
        redisTemplate.delete("talentflow:name");
        redisTemplate.delete("talentflow:counter");
        redisTemplate.delete("talentflow:user:101:role");
        redisTemplate.delete("talentflow:employee:101");
        redisTemplate.delete("talentflow:notifications");
    }

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void testRedisConnection() {

        redisTemplate.opsForValue()
                .set("talentflow:test", "Redis Connected");

        String value = redisTemplate.opsForValue()
                .get("talentflow:test");

        assertEquals("Redis Connected", value);
    }

    @Test
    void redisCommands() {
        redisTemplate.opsForValue().set("talentflow:name", "TalentFlow");

        redisTemplate.opsForValue().set("talentflow:counter", "100");

        redisTemplate.opsForValue().increment("talentflow:counter");

        String value = redisTemplate.opsForValue().get("talentflow:name");

        String counter = redisTemplate.opsForValue().get("talentflow:counter");

        assertEquals("TalentFlow", value);
        assertEquals("101", counter);

        // Check whether key exists
        Boolean hasKeyBeforeDelete = redisTemplate.hasKey("talentflow:name");
        assertTrue(hasKeyBeforeDelete);

        // Delete key
        redisTemplate.delete("talentflow:name");

        Boolean hasKeyAfterDelete = redisTemplate.hasKey("talentflow:name");
        assertFalse(hasKeyAfterDelete);
    }

    @Test
    void redisDataTypes() {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        ops.set("talentflow:user:101:role", "EMPLOYEE");

        String value = ops.get("talentflow:user:101:role");

        assertEquals("EMPLOYEE", value);

        HashMap<String, String> employee = new HashMap<>();
        employee.put("name", "asheef");
        employee.put("role", "admin");
        employee.put("department", "Engineering");

        redisTemplate.opsForHash().putAll("talentflow:employee:101", employee);

        Object depar = redisTemplate.opsForHash().get("talentflow:employee:101", "department");


        assertEquals("Engineering", depar);

        Map<Object, Object> entries = redisTemplate.opsForHash().entries("talentflow:employee:101");

        assertEquals(employee, entries);
    }

    @Test
    void redisListDataType() {
        String key = "talentflow:notifications";
        ListOperations<String, String> ops = redisTemplate.opsForList();

        ops.rightPush(key, "Welcome email");
        ops.rightPush(key, "Application received");
        ops.rightPush(key, "Interview scheduled");

        List<String> range = ops.range(key, 0, -1);

        assertEquals(3, range.size());
        assertEquals("Welcome email", range.get(0));
        assertEquals("Application received", range.get(1));
        assertEquals("Interview scheduled", range.get(2));

        redisTemplate.delete(key);
    }

    @Test
    void redisSetDataType() {
        String key = "talentflow:active-employees";
        SetOperations<String, String> ops = redisTemplate.opsForSet();
        ops.add(key, "101");
        ops.add(key, "102");
        ops.add(key, "101");
        ops.add(key, "103");
        ops.add(key, "104");

        Set<String> members = ops.members(key);
        assertEquals(4, members.size());

        assertTrue(ops.isMember(key, "102"));

        ops.remove(key, "102");
        assertFalse(ops.isMember(key, "102"));

        Set<String> updatedMembers = ops.members(key);

        assertEquals(3, updatedMembers.size());
        redisTemplate.delete(key);
    }


    @Test
    void redisSortedSetDataType() {
        ZSetOperations<String, String> ops = redisTemplate.opsForZSet();
        String key = "talentflow:applicant-ranking";
        ops.add(key, "applicant:101", 85);
        ops.add(key, "applicant2:102", 75);
        ops.add(key, "appli:103", 96);
        ops.add(key, "applicant:104", 65);

        Set<String> range = ops.reverseRange(key, 0, -1);

        assertEquals("appli:103", range.stream().findFirst().get());

        Double score = ops.score(key, "applicant:101");
        assertEquals(85, score);

        assertEquals(4L, ops.size(key));

        ops.remove(key, "appli:103");

        assertEquals(3L, ops.size(key));
    }

    @Test
    void redisTTL() {

        String key = "talentflow:otp:101";
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        ops.set(key, "482916", Duration.ofSeconds(60));

        String otp = ops.get(key);

        assertEquals("482916", otp);

        Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);

        assertTrue(expire > 0);
        assertTrue(expire <= 60);

        Boolean isKeyExist = redisTemplate.hasKey(key);

        assertTrue(isKeyExist);

        redisTemplate.delete(key);

        Boolean isKeyExistAfterDelete = redisTemplate.hasKey(key);

        assertFalse(isKeyExistAfterDelete);
    }

    @Test
    void redisTTlOtpExpireCheck() throws InterruptedException {

        String key = "talentflow:otp:101";
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        ops.set(key, "1234", Duration.ofSeconds(5));

        Boolean hasKey = redisTemplate.hasKey(key);

        assertEquals(Boolean.TRUE, hasKey);
        Thread.sleep(6000);

        Boolean hasKeyAfterExpiry = redisTemplate.hasKey(key);

        assertFalse(hasKeyAfterExpiry);

        assertNull(ops.get(key));

    }

    @Test
    void redisPersist() {
        String key = "talentflow:test:persist";

        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        ops.set(key, "123456", Duration.ofSeconds(60));

        Long expire = redisTemplate.getExpire(key);

        assertTrue(expire > 0);

        redisTemplate.persist(key);

        Long expire1 = redisTemplate.getExpire(key);

        assertEquals(-1L, expire1);

        assertTrue(redisTemplate.hasKey(key));
    }
}