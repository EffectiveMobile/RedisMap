package org.redis;

import org.redis.service.RedisMap;

public class Main {
    public static void main(String[] args) {
        RedisMap map = new RedisMap("redisMap");

        map.clear();

        map.put("name", "Alice");
        map.put("city", "Wonderland");

        System.out.println("name: " + map.get("name"));
        System.out.println("city: " + map.get("city"));

        System.out.println("size: " + map.size());

        System.out.println("containsKey('name'): " + map.containsKey("name"));
        System.out.println("containsValue('Wonderland'): " + map.containsValue("Wonderland"));

        System.out.println("Keys: " + map.keySet());
        System.out.println("Values: " + map.values());

    }
}
