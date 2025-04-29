package org.redis;

import org.redis.service.RedisMap;
import redis.clients.jedis.Jedis;

import java.util.Map;

public class Main {
    public static void main(String[] args) {

        System.out.println("Hello world!");
        Jedis jedis = new Jedis("localhost", 6379);
        try (RedisMap redisAPI = new RedisMap("map", jedis)) {
            System.out.println(redisAPI.get("testKey"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}