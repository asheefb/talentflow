package com.asheef.talentflow;

import com.asheef.talentflow.common.dto.ApplicantRedisDTO;
import com.fasterxml.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class RedisSerializationTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRedisSerialization() throws JacksonException {

        ApplicantRedisDTO dto =
                new ApplicantRedisDTO(123L, "Asheef", "a@gmail.com");

        String key = "talentflow:applicant:" + dto.getId();

        String json = objectMapper.writeValueAsString(dto);

        redisTemplate.opsForValue().set(key, json);

        // Retrieve JSON from Redis
        Object jsonFromRedis = redisTemplate.opsForValue().get(key);

        assertNotNull(jsonFromRedis);

        // Deserialization: JSON String -> Java Object
        ApplicantRedisDTO dtoFromRedis =
                objectMapper.readValue(jsonFromRedis.toString(), ApplicantRedisDTO.class);

        assertNotNull(dtoFromRedis);
        assertEquals(123L, dtoFromRedis.getId());
        assertEquals("Asheef", dtoFromRedis.getName());
        assertEquals("a@gmail.com", dtoFromRedis.getEmail());

        redisTemplate.delete(key);
    }
}