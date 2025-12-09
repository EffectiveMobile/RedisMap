package org.redis;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String, String> redisMap = new RedisMap();
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        System.out.println(redisMap.get("key1"));
        System.out.println(redisMap.get("key2"));

        try (RedisMap redisMap2 = new RedisMap()) {
            redisMap2.put("key1", "value12");
            redisMap2.put("key2", "value23");
            System.out.println(redisMap2.get("key1"));
            System.out.println(redisMap2.get("key2"));
        }


    }
}