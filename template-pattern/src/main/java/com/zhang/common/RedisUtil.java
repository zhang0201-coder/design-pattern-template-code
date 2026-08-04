package com.zhang.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public Object get(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        if (value.chars().allMatch(Character::isDigit) || (value.startsWith("-") && value.substring(1).chars().allMatch(Character::isDigit))) {
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        return value;
    }

    public <T> T get(String key, Class<T> clazz) {
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value, clazz);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Redis value deserialize failed, key=" + key, e);
        }
    }

    public void put(String key, Object value) {
        stringRedisTemplate.opsForValue().set(key, stringify(value));
    }

    public void put(String key, Object value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, stringify(value), timeout, unit);
    }

    public void put(String key, Object value, Duration ttl) {
        stringRedisTemplate.opsForValue().set(key, stringify(value), ttl);
    }

    public void delKey(String key) {
        stringRedisTemplate.delete(key);
    }

    private String stringify(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Redis value serialize failed", e);
        }
    }
}
