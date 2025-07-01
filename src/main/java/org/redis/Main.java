package org.redis;

import redis.clients.jedis.Jedis;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Jedis jedis = new Jedis("localhost", 6379);
        Map<String, String> mapRedis = new RedisMap(jedis);

        mapRedis.put("1", "Polina");
        mapRedis.put("2", "Lina");
        mapRedis.put("3", "Alina");
        mapRedis.put("4", "Karolina");
        System.out.println(mapRedis.get("4"));

        System.out.println(mapRedis.containsKey("9"));
    }
}