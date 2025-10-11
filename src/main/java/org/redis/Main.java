package org.redis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String, String> redis = new RedisMap("localhost", 6379);
        redis.put("A", "B");
        redis.put("C", "C");
        redis.put("D", "A");
        redis.put("H", "C");
        redis.put("Y", "A");


        System.out.println(redis.keySet());
        System.out.println(redis.values());
        System.out.println(redis.entrySet());
        System.out.println(redis.size());
        redis.keySet().removeAll(List.of("A", "C"));
        System.out.println();
        System.out.println(redis.keySet());
        System.out.println(redis.values());
        System.out.println(redis.entrySet());

        redis.keySet().retainAll(List.of("H"));
        System.out.println(redis);
    }
}