package com.zhang.common;


import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RedisUtil {

    private final Map<String, Object> map;

    public RedisUtil() {
        map = new ConcurrentHashMap<>();
    }

    public Object get(String key) {
        return map.get(key);
    }

    public void put(String key, Object value) {
        map.put(key, value);
    }

    public void delKey(String key) {
        map.remove(key);
    }
}
