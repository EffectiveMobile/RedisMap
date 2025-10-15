package org.redis;

import org.redis.map.RedisMap;
import redis.clients.jedis.Jedis;

public class Main {
    public static void main(String[] args) {

        Jedis jedis = new Jedis("localhost", 6379);

        jedis.set("first", "Hello Rediss!");

        String value = jedis.get("first");
        System.out.println("Value from Redis: " + value);

        RedisMap redisMap = new RedisMap(jedis);

        redisMap.put("first", "Hello Rediss!");

        redisMap.put("second", "Hello Rediss!");

        System.out.println("redisMap.get(\"first\") = " + redisMap.get("first"));


    }
}