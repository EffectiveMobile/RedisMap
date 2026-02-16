package org.redis;

import redis.clients.jedis.Jedis;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String, String> map = new RedisMap(new Jedis("localhost", 6379));

        map.putAll(Map.of(
                "User 1", "123",
                "User 2", "456",
                "User 3", "789"
        ));

        System.out.println("KeySet: " + map.keySet());
        System.out.println("Values: " + map.values());
        System.out.println("Size: " + map.size());

        map.clear();
        System.out.println("IsEmpty " + map.isEmpty());

    }
}