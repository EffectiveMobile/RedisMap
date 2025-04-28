package org.redis;

import org.redis.service.RedisMap;

import java.util.Map;

public class Main {
    public static void main(String[] args) {

        System.out.println("Hello world!");

        try (RedisMap redisAPI = new RedisMap("map")){

            redisAPI.put("testKey", "testValue");


            System.out.println(redisAPI.get("testKey"));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}